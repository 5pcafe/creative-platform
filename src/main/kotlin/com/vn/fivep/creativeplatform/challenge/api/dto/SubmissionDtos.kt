package com.vn.fivep.creativeplatform.challenge.api.dto

import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonTypeInfo
import com.fasterxml.jackson.annotation.JsonTypeName
import com.vn.fivep.creativeplatform.challenge.domain.model.SubmissionState
import java.time.Instant
import java.util.UUID

data class AttemptResponse(
    val attemptId: UUID,
    val questionSetId: UUID,
    val startedAt: Instant,
    val state: SubmissionState
)

data class SubmissionResponse(
    val attemptId: UUID,
    val questionSetId: UUID,
    val userId: String?,
    val state: SubmissionState,
    val startedAt: Instant,
    val submittedAt: Instant?,
    val evaluatedAt: Instant?,
    val score: Int?,
    val feedback: String?,
    val answers: List<AnswerResponse>
)

data class SubmissionHistoryResponse(
    val attemptId: UUID,
    val userId: String?,
    val state: SubmissionState,
    val startedAt: Instant,
    val submittedAt: Instant?,
    val evaluatedAt: Instant?,
    val score: Int?,
    val feedback: String?,
    val questionSet: SubmissionHistoryQuestionSet,
    val questions: List<SubmissionHistoryQuestionResponse>
)

data class SubmissionHistoryQuestionSet(
    val id: UUID,
    val title: String,
    val description: String,
    val objective: String,
    val banner: String?
)

data class SubmissionHistoryQuestionResponse(
    val id: UUID,
    val type: String,
    val prompt: String,
    val position: Int,
    val content: QuestionContentResponse,
    val answer: AnswerContentResponse?
)

data class SubmitAttemptRequest(
    val answers: List<AnswerRequest>
)

data class AnswerRequest(
    val questionId: UUID,
    val content: AnswerContentRequest
)

data class AnswerResponse(
    val questionId: UUID,
    val content: AnswerContentResponse
)

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@JsonSubTypes(
    JsonSubTypes.Type(AnswerContentRequest.Choice::class, name = "CHOICE"),
    JsonSubTypes.Type(AnswerContentRequest.Essay::class, name = "ESSAY"),
    JsonSubTypes.Type(AnswerContentRequest.Rating::class, name = "RATING"),
    JsonSubTypes.Type(AnswerContentRequest.KeywordList::class, name = "KEYWORD_LIST")
)
sealed interface AnswerContentRequest {
    @JsonTypeName("CHOICE")
    data class Choice(val selectedIndexes: List<Int>) : AnswerContentRequest

    @JsonTypeName("ESSAY")
    data class Essay(val text: String) : AnswerContentRequest

    @JsonTypeName("RATING")
    data class Rating(val value: Int) : AnswerContentRequest

    @JsonTypeName("KEYWORD_LIST")
    data class KeywordList(val keywords: List<String>) : AnswerContentRequest
}

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@JsonSubTypes(
    JsonSubTypes.Type(AnswerContentResponse.Choice::class, name = "CHOICE"),
    JsonSubTypes.Type(AnswerContentResponse.Essay::class, name = "ESSAY"),
    JsonSubTypes.Type(AnswerContentResponse.Rating::class, name = "RATING"),
    JsonSubTypes.Type(AnswerContentResponse.KeywordList::class, name = "KEYWORD_LIST")
)
sealed interface AnswerContentResponse {
    @JsonTypeName("CHOICE")
    data class Choice(val selectedIndexes: List<Int>) : AnswerContentResponse

    @JsonTypeName("ESSAY")
    data class Essay(val text: String) : AnswerContentResponse

    @JsonTypeName("RATING")
    data class Rating(val value: Int) : AnswerContentResponse

    @JsonTypeName("KEYWORD_LIST")
    data class KeywordList(val keywords: List<String>) : AnswerContentResponse
}

data class AttemptWithQuestionsResponse(
    val attemptId: UUID,
    val questionSetId: UUID,
    val startedAt: Instant,
    val state: SubmissionState,
    val title: String,
    val description: String,
    val objective: String,
    val questions: List<QuestionResponse>
)

data class QuestionResponse(
    val id: UUID,
    val type: String,
    val prompt: String,
    val position: Int,
    val content: QuestionContentResponse
)

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXTERNAL_PROPERTY, property = "type")
@JsonSubTypes(
    JsonSubTypes.Type(value = QuestionContentResponse.MultipleChoices::class, name = "MULTIPLE_CHOICES"),
    JsonSubTypes.Type(value = QuestionContentResponse.Essay::class,           name = "ESSAY"),
    JsonSubTypes.Type(value = QuestionContentResponse.RatingScale::class,     name = "RATING_SCALE"),
    JsonSubTypes.Type(value = QuestionContentResponse.KeywordListing::class,  name = "KEYWORD_LISTING"),
)
sealed interface QuestionContentResponse {
    data class MultipleChoices(
        val options: List<String>
    ) : QuestionContentResponse

    data class Essay(
        val expectedLength: Int,
        val userInstruction: String
    ) : QuestionContentResponse

    data class RatingScale(
        val min: Int,
        val max: Int,
        val labels: Map<Int, String>
    ) : QuestionContentResponse

    data class KeywordListing(
        val minRequired: Int
    ) : QuestionContentResponse
}
