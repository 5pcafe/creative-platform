package com.vn.fivep.creativeplatform.challenge.api.mapper

import com.vn.fivep.creativeplatform.challenge.api.dto.AnswerContentRequest
import com.vn.fivep.creativeplatform.challenge.api.dto.AnswerContentResponse
import com.vn.fivep.creativeplatform.challenge.api.dto.AnswerRequest
import com.vn.fivep.creativeplatform.challenge.api.dto.AnswerResponse
import com.vn.fivep.creativeplatform.challenge.api.dto.AttemptResponse
import com.vn.fivep.creativeplatform.challenge.api.dto.AttemptWithQuestionsResponse
import com.vn.fivep.creativeplatform.challenge.api.dto.QuestionContentResponse
import com.vn.fivep.creativeplatform.challenge.api.dto.QuestionResponse
import com.vn.fivep.creativeplatform.challenge.api.dto.SubmissionHistoryQuestionResponse
import com.vn.fivep.creativeplatform.challenge.api.dto.SubmissionHistoryQuestionSet
import com.vn.fivep.creativeplatform.challenge.api.dto.SubmissionHistoryResponse
import com.vn.fivep.creativeplatform.challenge.api.dto.SubmissionResponse
import com.vn.fivep.creativeplatform.challenge.api.dto.SubmitAttemptRequest
import com.vn.fivep.creativeplatform.challenge.domain.model.Answer
import com.vn.fivep.creativeplatform.challenge.domain.model.AnswerContent
import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionContent
import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionSet
import com.vn.fivep.creativeplatform.challenge.domain.model.Submission

fun Submission.toAttemptResponse(): AttemptResponse =
    AttemptResponse(
        attemptId = id ?: error("Submission id missing"),
        questionSetId = questionSetId,
        startedAt = startedAt,
        state = state
    )

fun Submission.toResponse(): SubmissionResponse =
    SubmissionResponse(
        attemptId = id ?: error("Submission id missing"),
        questionSetId = questionSetId,
        userId = userId,
        state = state,
        startedAt = startedAt,
        submittedAt = submittedAt,
        evaluatedAt = evaluatedAt,
        score = score,
        feedback = feedback,
        answers = answers.map(Answer::toResponse)
    )

fun SubmitAttemptRequest.toDomain(): List<Answer> =
    answers.map(AnswerRequest::toDomain)

private fun AnswerRequest.toDomain(): Answer =
    Answer(
        questionId = questionId,
        content = content.toDomain()
    )

private fun AnswerContentRequest.toDomain(): AnswerContent =
    when (this) {
        is AnswerContentRequest.Choice -> AnswerContent.Choice(selectedIndexes)
        is AnswerContentRequest.Essay -> AnswerContent.Essay(text)
        is AnswerContentRequest.Rating -> AnswerContent.Rating(value)
        is AnswerContentRequest.KeywordList -> AnswerContent.KeywordList(keywords)
    }

private fun Answer.toResponse(): AnswerResponse =
    AnswerResponse(
        questionId = questionId,
        content = content.toResponse()
    )

private fun AnswerContent.toResponse(): AnswerContentResponse =
    when (this) {
        is AnswerContent.Choice -> AnswerContentResponse.Choice(selectedIndexes)
        is AnswerContent.Essay -> AnswerContentResponse.Essay(text)
        is AnswerContent.Rating -> AnswerContentResponse.Rating(value)
        is AnswerContent.KeywordList -> AnswerContentResponse.KeywordList(keywords)
    }

private fun QuestionContent.toResponse(): QuestionContentResponse =
    when (this) {
        is QuestionContent.MultipleChoices -> QuestionContentResponse.MultipleChoices(options)
        is QuestionContent.Essay -> QuestionContentResponse.Essay(expectedLength, userInstruction)
        is QuestionContent.RatingScale -> QuestionContentResponse.RatingScale(min, max, labels)
        is QuestionContent.KeywordListing -> QuestionContentResponse.KeywordListing(minRequired)
    }

fun Submission.toAttemptWithQuestionsResponse(set: QuestionSet): AttemptWithQuestionsResponse =
    AttemptWithQuestionsResponse(
        attemptId = id!!,
        questionSetId = set.id!!,
        state = state,
        title = set.title,
        description = set.description,
        objective = set.objective.name,
        questions = set.questions.sortedBy { it.position }.map { q ->
            QuestionResponse(
                id = q.id!!,
                type = q.type.name,
                prompt = q.prompt,
                position = q.position,
                content = q.content.toResponse()
            )
        },
        startedAt = startedAt
    )

fun Submission.toHistoryResponse(set: QuestionSet): SubmissionHistoryResponse {
    val attemptId = id ?: error("Submission id missing")
    val questionSetId = set.id ?: error("Question set id missing")
    val answersByQuestionId = answers.associateBy { it.questionId }

    return SubmissionHistoryResponse(
        attemptId = attemptId,
        userId = userId,
        state = state,
        startedAt = startedAt,
        submittedAt = submittedAt,
        evaluatedAt = evaluatedAt,
        score = score,
        feedback = feedback,
        questionSet = SubmissionHistoryQuestionSet(
            id = questionSetId,
            title = set.title,
            description = set.description,
            objective = set.objective.name,
            banner = set.banner
        ),
        questions = set.questions
            .sortedBy { it.position }
            .map { question ->
                val questionId = question.id ?: error("Question id missing for set $questionSetId")
                val answer = answersByQuestionId[questionId]

                SubmissionHistoryQuestionResponse(
                    id = questionId,
                    type = question.type.name,
                    prompt = question.prompt,
                    position = question.position,
                    content = question.content.toResponse(),
                    answer = answer?.content?.toResponse()
                )
            }
    )
}
