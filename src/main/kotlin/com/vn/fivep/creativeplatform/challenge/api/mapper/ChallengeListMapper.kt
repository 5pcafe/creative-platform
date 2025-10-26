package com.vn.fivep.creativeplatform.challenge.api.mapper

import com.vn.fivep.creativeplatform.challenge.api.dto.QuestionSetSummary
import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionSet
import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionType


fun QuestionSet.toSummary(): QuestionSetSummary {
        val mcq   = this.questions.count { it.type == QuestionType.MULTIPLE_CHOICES }
        val essay = this.questions.count { it.type == QuestionType.ESSAY }
        val rate  = this.questions.count { it.type == QuestionType.RATING_SCALE }
        val keyw  = this.questions.count { it.type == QuestionType.KEYWORD_LISTING }

        return QuestionSetSummary(
            id = this.id!!,
            title = this.title,
            description = this.description,
            banner = this.banner,
            group = this.group,
            countMultipleChoices = mcq,
            countEssay = essay,
            countRatingScale = rate,
            countKeywordListing = keyw
        )
    }
