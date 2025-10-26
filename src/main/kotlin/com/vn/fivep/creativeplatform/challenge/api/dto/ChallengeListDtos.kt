package com.vn.fivep.creativeplatform.challenge.api.dto

import java.util.UUID

data class ChallengeGroupResponse(
    val objective: String,
    val items: List<QuestionSetSummary>
)

data class QuestionSetSummary(
    val id: UUID,
    val title: String,
    val description: String,
    val banner: String? = null,
    val group: Set<String>,
    val countMultipleChoices: Int,
    val countEssay: Int,
    val countRatingScale: Int,
    val countKeywordListing: Int
)
