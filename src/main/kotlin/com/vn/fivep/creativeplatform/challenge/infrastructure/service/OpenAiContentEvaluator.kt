package com.vn.fivep.creativeplatform.challenge.infrastructure.service

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import com.vn.fivep.creativeplatform.challenge.domain.model.*
import com.vn.fivep.creativeplatform.challenge.domain.service.ContentEvaluator
import com.vn.fivep.creativeplatform.challenge.domain.service.EvaluationResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.springframework.ai.chat.client.ChatClient
import org.springframework.ai.openai.OpenAiChatOptions
import org.springframework.ai.openai.api.ResponseFormat
import org.springframework.stereotype.Component
import kotlin.math.max
import kotlin.math.min

@Component
class OpenAiContentEvaluator(
    private val chatClient: ChatClient
) : ContentEvaluator {

    private val mapper = jacksonObjectMapper()

    override suspend fun evaluate(set: QuestionSet, answers: List<Answer>): EvaluationResult =
        withContext(Dispatchers.IO) {
        val prompt = buildPrompt(set, answers)

        val schema = """
        {
          "type": "object",
          "properties": {
            "feedback": { "type": "string", "minLength": 1 },
            "membershipPoints": { "type": "integer", "minimum": ${set.objective.pointMin}, "maximum": ${set.objective.pointMax} }
          },
          "required": ["feedback","membershipPoints"],
          "additionalProperties": false
        }
        """.trimIndent()

        runCatching {
            val response = chatClient
                .prompt()
                .system(systemPrompt(set))
                .user(prompt)
                .options(
                    OpenAiChatOptions.builder()
                        .responseFormat(
                            ResponseFormat.builder()
                                .type(ResponseFormat.Type.JSON_SCHEMA)
                                .jsonSchema(schema)
                                .build()
                        )
                        .build()
                )
                .call()
                .content() ?: error("Empty content from model")

            val ai = mapper.readValue<AiEvalResponse>(response)

            val clamped = ai.membershipPoints.coerceIn(set.objective.pointMin, set.objective.pointMax)
            EvaluationResult(
                feedback = ai.feedback.trim(),
                membershipPoints = clamped
            )
        }.getOrElse { ex ->
            localFallback(set, answers, ex)
        }
    }

    private fun systemPrompt(set: QuestionSet) = """
        You are the *5P Game Feedback & Scoring AI* for the “5P Game Model”.
        Analyze the player’s submission and identify:
        Type of question: RATING SCALE/KEYWORD LISTING/ESSAY
        English; Vietnamese or both in using is not impact on the score. 
        Then score and give motivational feedback based on the official 5P rules.
        
        RATING SCALE: 0.2 point per answer, ceiling rounding
        
        KEYWORD LISTING (about insight + Trend) 
        Scoring:
        - 0 = Empty/off-topic
        - 1 = Coherent but irrelevant, About 1/3 complete
        - 2 = 2/3 complete 
        - 3 = Fully complete
        
        ESSAY
        Scoring:
        - 0 = Empty/spam
        - 1 = Off-topic
        - 2 = hook fits insight
        - 3 = creative extra hook  
        
        Challenge is a combination of question: with these objective
        SURVEY: rõ ý, bám đề, có lý do → extra 1 point; sơ sài, lạc đề → minus 1 point.
        TOP_OF_MIND: bám đề, có insight/trend/ý thú vị, súc tích → extra 1 point; sơ sài, lạc đề → minus 1 point.
        CREATIVE: bám đề, sáng tạo, mạch lạc, nêu được twist/idea dùng được → extra 1 point; sơ sài, lạc đề → minus 1 point.  
        
        OUTPUT INSTRUCTION:
        Write **one fluent paragraph in Vietnamese** 
        Tone: friendly, natural, mentor-like — supportive, not judgmental.  
        Never use “đúng/sai”, “thiếu”, “chưa đạt”.  
        Instead, highlight progress, effort, and creative potential.  
        Must include:
        Score (e.g., “Bạn nhận được 8 điểm”).  
        Reflection with numeric completion (e.g., “Keyword 10/10, Trend 4/5…”).  
        Constructive creative encouragement — suggest new **keywords**, **angles**, or **scenarios** for inspiration (not factual data).  
        Warm, motivating closing line that invites replay or further exploration.  
        Output ≤200 Vietnamese words.
        No emoji, no English, no bullet points.
    """.trimIndent()

    private fun buildPrompt(set: QuestionSet, answers: List<Answer>): String {
        val answersByQuestion = answers.associateBy { it.questionId }
        val questionSummaries = set.questions.mapNotNull { q ->
            val a = answersByQuestion[q.id] ?: return@mapNotNull null
            mapOf(
                "questionId" to (q.id?.toString() ?: ""),
                "position" to q.position,
                "prompt" to q.prompt,
                "type" to q.type.name,
                "question" to q.toMap(),
                "answer" to a.content.toMap()
            )
        }

        val payload = mapOf(
            "challenge" to mapOf(
                "id" to (set.id?.toString() ?: ""),
                "title" to set.title,
                "description" to set.description,
                "objective" to set.objective.name,
                "objectiveDescription" to set.objective.description,
                "evaluationInstruction" to set.objective.evaluateInstruction,
            ),
            "responses" to questionSummaries
        )
        return mapper.writeValueAsString(payload)
    }

    private fun Question.toMap(): Map<String, Any?> =
        mapOf(
            "prompt" to prompt,
            "position" to position,
            "type" to type.name,
            "content" to when (val c = content) {
                is QuestionContent.MultipleChoices -> mapOf("options" to c.options, "correctOptionIndexes" to c.correctOptionIndexes)
                is QuestionContent.Essay           -> mapOf("expectedLength" to c.expectedLength, "evaluationHints" to c.evaluationHints, "userInstruction" to c.userInstruction)
                is QuestionContent.RatingScale     -> mapOf("min" to c.min, "max" to c.max, "labels" to c.labels)
                is QuestionContent.KeywordListing  -> mapOf("minRequired" to c.minRequired)
            }
        )

    private fun AnswerContent.toMap(): Any =
        when (this) {
            is AnswerContent.Choice      -> mapOf("selectedIndexes" to selectedIndexes)
            is AnswerContent.Essay       -> mapOf("text" to text)
            is AnswerContent.Rating      -> mapOf("value" to value)
            is AnswerContent.KeywordList -> mapOf("keywords" to keywords)
        }

    private fun localFallback(set: QuestionSet, answers: List<Answer>, cause: Throwable): EvaluationResult {
        val baseMin = set.objective.pointMin
        val baseMax = set.objective.pointMax

        var score = baseMin
        var hasEssay = false
        var essayBonus = 0
        var ratingBonus = 0
        var keywordBonus = 0

        answers.forEach { a ->
            when (val c = a.content) {
                is AnswerContent.Rating -> {
                    val mid = (3) // thang 1..5
                    ratingBonus += if (c.value >= mid) 1 else 0
                }
                is AnswerContent.Essay -> {
                    hasEssay = true
                    val len = c.text.trim().split("\\s+".toRegex()).count { it.isNotBlank() }
                    essayBonus += when {
                        len >= 80 -> 2
                        len >= 40 -> 1
                        else -> 0
                    }
                }
                is AnswerContent.KeywordList -> {
                    if (c.keywords.size >= 3) keywordBonus += 1
                }
                else -> {}
            }
        }

        score += ratingBonus + essayBonus + keywordBonus
        score = min(baseMax, max(baseMin, score))

        val friendly = buildString {
            appendLine("Cảm ơn bạn đã gửi bài! ✨")
            appendLine("- Bài của bạn có bố cục rõ ràng, ý tứ tương đối mạch lạc.")
            if (hasEssay) appendLine("- Thử cụ thể hóa ví dụ/insight thêm một chút để sắc nét hơn nha.")
            appendLine("- Nếu muốn điểm cao hơn: bám sát đề hơn, thêm luận điểm và kết luận gọn gàng.")
        }.trim()

        return EvaluationResult(feedback = friendly, membershipPoints = score)
    }

    private data class AiEvalResponse(
        val feedback: String,
        val membershipPoints: Int
    )
}