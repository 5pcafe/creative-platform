package com.vn.fivep.creativeplatform.backoffice.api.mapper

import com.vn.fivep.creativeplatform.backoffice.api.dto.CreateQuestionSetRequest
import com.vn.fivep.creativeplatform.backoffice.api.dto.QuestionCreateDto
import com.vn.fivep.creativeplatform.backoffice.api.dto.QuestionDetail
import com.vn.fivep.creativeplatform.backoffice.api.dto.QuestionSetDetailResponse
import com.vn.fivep.creativeplatform.backoffice.api.dto.QuestionSetSummaryResponse
import com.vn.fivep.creativeplatform.backoffice.api.dto.UpdateQuestionSetRequest
import com.vn.fivep.creativeplatform.challenge.domain.model.Question
import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionContent
import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionSet
import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionSetStatus
import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionType
import java.util.UUID

class QuestionSetMapper {
    fun toDomainCreate(req: CreateQuestionSetRequest): QuestionSet =
        QuestionSet(
            id = null,
            title = req.title,
            description = req.description,
            objective = req.objective,
            status = QuestionSetStatus.CREATED,
            group = req.group,
            priority = req.priority,
            questions = req.questions.mapIndexed { idx, q -> q.toDomain(idx) },
            createdAt = null,
            updatedAt = null
        )

    fun toDomainUpdate(id: UUID, req: UpdateQuestionSetRequest, current: QuestionSet): QuestionSet =
        QuestionSet(
            id = id,
            title = req.title,
            description = req.description,
            objective = req.objective,
            status = req.status,
            group = req.group,
            priority = req.priority,
            questions = req.questions.mapIndexed { idx, q -> q.toDomain(idx) },
            createdAt = current.createdAt,
            updatedAt = current.updatedAt
        )

    private fun QuestionCreateDto.toDomain(defaultIndex: Int): Question {
        val pos = position ?: defaultIndex
        val content: QuestionContent = when (type) {
            QuestionType.MULTIPLE_CHOICES ->
                QuestionContent.MultipleChoices(
                    options = options.orEmpty(),
                    correctOptionIndexes = correctOptionIndexes.orEmpty()
                )
            QuestionType.ESSAY ->
                QuestionContent.Essay(
                    expectedLength = expectedLength ?: 0,
                    evaluationHints = evaluationHints.orEmpty(),
                    userInstruction = userInstruction.orEmpty()
                )
            QuestionType.RATING_SCALE ->
                QuestionContent.RatingScale(
                    min = min ?: 0,
                    max = max ?: 5,
                    labels = labels.orEmpty()
                )
            QuestionType.KEYWORD_LISTING ->
                QuestionContent.KeywordListing(
                    minRequired = (minRequired ?: 0)
                )
        }
        return Question(
            id = null,
            type = type,
            prompt = prompt,
            position = pos,
            content = content
        )
    }

    fun toSummary(qs: QuestionSet) = QuestionSetSummaryResponse(
        id = (qs.id ?: UUID(0, 0)).toString(),
        title = qs.title,
        description = qs.description,
        objective = qs.objective.name,
        status = qs.status.name,
        group = qs.group,
        priority = qs.priority,
        createdAt = qs.createdAt?.toString(),
        updatedAt = qs.updatedAt?.toString()
    )

    fun toDetail(qs: QuestionSet) = QuestionSetDetailResponse(
        id = (qs.id ?: UUID(0, 0)).toString(),
        title = qs.title,
        description = qs.description,
        objective = qs.objective.name,
        status = qs.status.name,
        group = qs.group,
        priority = qs.priority,
        createdAt = qs.createdAt?.toString(),
        updatedAt = qs.updatedAt?.toString(),
        questions = qs.questions.map {
            QuestionDetail(
                type = it.type.name,
                prompt = it.prompt,
                position = it.position,
                content = it.content,
            )
        }
    )
}