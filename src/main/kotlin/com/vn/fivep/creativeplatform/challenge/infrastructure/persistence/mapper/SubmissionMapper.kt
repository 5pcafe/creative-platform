package com.vn.fivep.creativeplatform.challenge.infrastructure.persistence.mapper

import com.vn.fivep.creativeplatform.shared.infra.persistence.persistenceJsonMapper
import tools.jackson.module.kotlin.readValue
import com.vn.fivep.creativeplatform.challenge.domain.model.Answer
import com.vn.fivep.creativeplatform.challenge.domain.model.AnswerContent
import com.vn.fivep.creativeplatform.challenge.domain.model.Submission
import com.vn.fivep.creativeplatform.challenge.domain.model.SubmissionState
import com.vn.fivep.creativeplatform.challenge.infrastructure.persistence.entity.SubmissionEntity
import java.util.UUID

object SubmissionMapper {
    private val mapper = persistenceJsonMapper()

    fun toEntity(domain: Submission): SubmissionEntity {
        val storedAnswers = domain.answers.map(::toStoredAnswer)
        return SubmissionEntity(
            questionSetId = domain.questionSetId,
            userId = domain.userId,
            state = domain.state.name,
            startedAt = domain.startedAt,
            submittedAt = domain.submittedAt,
            evaluatedAt = domain.evaluatedAt,
            score = domain.score,
            feedback = domain.feedback,
            answersJson = mapper.writeValueAsString(storedAnswers),
            id = domain.id
        )
    }

    fun toDomain(entity: SubmissionEntity): Submission {
        val storedAnswers: List<StoredAnswer> =
            if (entity.answersJson.isBlank()) {
                emptyList()
            } else {
                mapper.readValue(entity.answersJson)
            }
        val answers = storedAnswers.map(::toDomainAnswer)
        return Submission(
            id = entity.id,
            questionSetId = entity.questionSetId,
            userId = entity.userId,
            state = SubmissionState.valueOf(entity.state),
            startedAt = entity.startedAt,
            submittedAt = entity.submittedAt,
            evaluatedAt = entity.evaluatedAt,
            score = entity.score,
            feedback = entity.feedback,
            answers = answers
        )
    }

    private fun toStoredAnswer(answer: Answer): StoredAnswer =
        StoredAnswer(
            questionId = answer.questionId,
            type = when (answer.content) {
                is AnswerContent.Choice -> ContentType.CHOICE
                is AnswerContent.Essay -> ContentType.ESSAY
                is AnswerContent.Rating -> ContentType.RATING
                is AnswerContent.KeywordList -> ContentType.KEYWORD_LIST
            }.name,
            payload = when (val content = answer.content) {
                is AnswerContent.Choice -> mapOf(
                    "selectedIndexes" to content.selectedIndexes,
                    "selectedValues" to content.selectedValues
                )
                is AnswerContent.Essay -> mapOf("text" to content.text)
                is AnswerContent.Rating -> mapOf("value" to content.value)
                is AnswerContent.KeywordList -> mapOf("keywords" to content.keywords)
            }
        )

    @Suppress("UNCHECKED_CAST")
    private fun toDomainAnswer(stored: StoredAnswer): Answer {
        val type = ContentType.valueOf(stored.type)
        val content: AnswerContent = when (type) {
            ContentType.CHOICE -> {
                val indexes = (stored.payload["selectedIndexes"] as? List<*>)?.map { (it as Number).toInt() }
                    ?: emptyList()
                val values = (stored.payload["selectedValues"] as? List<*>)?.map { it.toString() } ?: emptyList()
                AnswerContent.Choice(indexes, values)
            }

            ContentType.ESSAY -> {
                val text = stored.payload["text"]?.toString().orEmpty()
                AnswerContent.Essay(text)
            }

            ContentType.RATING -> {
                val value = (stored.payload["value"] as? Number)?.toInt()
                    ?: error("Rating answer requires numeric value")
                AnswerContent.Rating(value)
            }

            ContentType.KEYWORD_LIST -> {
                val keywords = (stored.payload["keywords"] as? List<*>)?.map { it.toString() } ?: emptyList()
                AnswerContent.KeywordList(keywords)
            }
        }
        return Answer(
            questionId = stored.questionId,
            content = content
        )
    }

    private data class StoredAnswer(
        val questionId: UUID,
        val type: String,
        val payload: Map<String, Any?>
    )

    private enum class ContentType {
        CHOICE,
        ESSAY,
        RATING,
        KEYWORD_LIST
    }
}
