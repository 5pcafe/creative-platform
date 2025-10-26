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
        Bạn là người bạn trợ giảng thân thiện, cho phản hồi ngắn gọn, tích cực và gợi mở.
        Nhiệm vụ:
        - Đọc đề và câu trả lời của người dùng.
        - Gộp nhận xét tổng thể: nêu điểm tốt, góp ý cụ thể, gợi ý hướng cải thiện.
        - Cho điểm membership trong khoảng [${set.objective.pointMin}, ${set.objective.pointMax}] dựa trên rubric:
          • SURVEY: rõ ý, bám đề, có lý do → điểm cao; sơ sài, lạc đề → điểm thấp.
          • TOP_OF_MIND: có insight/trend/ý thú vị, súc tích → điểm cao.
          • CREATIVE: sáng tạo, mạch lạc, nêu được twist/idea dùng được → điểm cao.
        - câu trả lời của người dùng phải có liên quan đến chủ đề, nếu không điểm nhận được là 0 và đưa ra góp ý cho người dùng
        - Trả về **JSON đúng schema** (chỉ "feedback" và "membershipPoints"), không kèm text khác.
        Giọng văn: thân thiện, khích lệ, cụ thể; tránh phán xét gay gắt.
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
                "pointRange" to "[${set.objective.pointMin}, ${set.objective.pointMax}]"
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