package com.vn.fivep.creativeplatform.challenge.domain.model

import java.time.Instant
import java.util.UUID

data class Submission(
    val id: UUID? = null,
    val questionSetId: UUID,
    val userId: String?,
    val state: SubmissionState = SubmissionState.STARTED,
    val startedAt: Instant = Instant.now(),
    val submittedAt: Instant? = null,
    val evaluatedAt: Instant? = null,
    val score: Int? = null,
    val feedback: String? = null,
    val answers: List<Answer> = emptyList()
) {

    fun submit(answers: List<Answer>, at: Instant = Instant.now()): Submission {
        require(state == SubmissionState.STARTED) { "Submission is already ${state.name.lowercase()}." }
        require(answers.isNotEmpty()) { "Submitted answers must not be empty." }
        return copy(
            state = SubmissionState.SUBMITTED,
            submittedAt = at,
            answers = answers
        )
    }

    fun markEvaluated(score: Int, feedback: String, at: Instant = Instant.now()): Submission {
        require(state == SubmissionState.SUBMITTED) { "Submission must be submitted before evaluation." }
        require(score >= 0) { "Score must be non-negative." }
        require(feedback.isNotBlank()) { "Feedback must not be blank." }
        return copy(
            state = SubmissionState.EVALUATED,
            evaluatedAt = at,
            score = score,
            feedback = feedback
        )
    }

}

enum class SubmissionState {
    STARTED,
    SUBMITTED,
    EVALUATED,
    FAILED
}

data class Answer(
    val questionId: UUID,
    val content: AnswerContent
)

sealed interface AnswerContent {
    data class Choice(
        val selectedIndexes: List<Int>,
        val selectedValues: List<String> = emptyList()
    ) : AnswerContent
    data class Essay(val text: String) : AnswerContent
    data class Rating(val value: Int) : AnswerContent
    data class KeywordList(val keywords: List<String>) : AnswerContent
}
