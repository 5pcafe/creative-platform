package com.vn.fivep.creativeplatform.challenge.infrastructure.persistence.mapper

import com.vn.fivep.creativeplatform.shared.infra.persistence.persistenceJsonMapper
import tools.jackson.module.kotlin.readValue
import com.vn.fivep.creativeplatform.challenge.domain.model.Question
import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionContent
import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionType
import com.vn.fivep.creativeplatform.challenge.infrastructure.persistence.entity.QuestionEntity

object QuestionMapper {
    private val mapper = persistenceJsonMapper()

    fun toDomain(e: QuestionEntity): Question {
        val content: QuestionContent = mapper.readValue(e.contentJson)
        return Question(
            id = e.id,
            type = when (content) {
                is QuestionContent.MultipleChoices -> QuestionType.MULTIPLE_CHOICES
                is QuestionContent.Essay -> QuestionType.ESSAY
                is QuestionContent.RatingScale -> QuestionType.RATING_SCALE
                is QuestionContent.KeywordListing -> QuestionType.KEYWORD_LISTING
            },
            prompt = e.prompt,
            position = e.position,
            content = content
        )
    }

//    fun toEntity(q: Question): QuestionEntity =
//        QuestionEntity(
//            position = q.position,
//            type = q.type.name,
//            prompt = q.prompt,
//            contentJson = mapper.writeValueAsString(q.content),
//            id = q.id
//        )
}

