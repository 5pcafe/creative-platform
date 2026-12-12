package com.vn.fivep.creativeplatform.challenge.infrastructure.persistence.mapper

import com.vn.fivep.creativeplatform.shared.infra.persistence.persistenceJsonMapper
import com.vn.fivep.creativeplatform.challenge.domain.model.Question
import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionContent
import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionSet
import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionSetObjective
import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionSetStatus
import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionType
import com.vn.fivep.creativeplatform.challenge.infrastructure.persistence.entity.QuestionEntity
import com.vn.fivep.creativeplatform.challenge.infrastructure.persistence.entity.QuestionSetEntity
import tools.jackson.databind.ObjectMapper

import java.util.*

object QuestionSetMapper {

    private val mapper: ObjectMapper = persistenceJsonMapper()

    fun toEntitySet(domain: QuestionSet): QuestionSetEntity =
        QuestionSetEntity(
            id = domain.id,
            title = domain.title,
            description = domain.description,
            banner = domain.banner,
            objective = domain.objective.name,
            status = domain.status.name,
            group = domain.group,
            priority = domain.priority,
            hideOnChallenge = domain.hideOnChallenge,
            createdAt = domain.createdAt,
            updatedAt = domain.updatedAt
        )

    fun toEntityQuestions(setId: UUID, questions: List<Question>): List<QuestionEntity> =
        questions.map { q ->
            QuestionEntity(
                questionSetId = setId,
                type = q.type.name,
                prompt = q.prompt,
                position = q.position,
                contentJson = mapper.writeValueAsString(q.content),
                id = q.id
            )
        }

    fun toDomain(set: QuestionSetEntity, qEntities: List<QuestionEntity>): QuestionSet =
        QuestionSet(
            id = set.id,
            title = set.title,
            description = set.description,
            banner = set.banner,
            objective = QuestionSetObjective.valueOf(set.objective),
            status = QuestionSetStatus.valueOf(set.status),
            group = set.group.toSet(),
            priority = set.priority,
            hideOnChallenge = set.hideOnChallenge,
            createdAt = set.createdAt,
            updatedAt = set.updatedAt,
            questions = qEntities.sortedBy { it.position }.map { e ->
                val content: QuestionContent = when (e.type) {
                    "MULTIPLE_CHOICES" -> mapper.readValue(e.contentJson, QuestionContent.MultipleChoices::class.java)
                    "ESSAY" -> mapper.readValue(e.contentJson, QuestionContent.Essay::class.java)
                    "RATING_SCALE" -> mapper.readValue(e.contentJson, QuestionContent.RatingScale::class.java)
                    "KEYWORD_LISTING" -> mapper.readValue(e.contentJson, QuestionContent.KeywordListing::class.java)
                    else -> error("Unknown question type: ${e.type}")
                }

                Question(
                    id = e.id,
                    type = QuestionType.valueOf(e.type),
                    prompt = e.prompt,
                    position = e.position,
                    content = content
                )
            }
        )

}
