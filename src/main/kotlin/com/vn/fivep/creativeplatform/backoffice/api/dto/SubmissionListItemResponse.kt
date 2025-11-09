package com.vn.fivep.creativeplatform.backoffice.api.dto

import java.time.Instant
import java.util.UUID

data class SubmissionListItemResponse(
    val id: UUID,
    val userId: String?,
    val questionSetId: UUID,
    val questionSetTitle: String,
    val score: Int?,
    val submittedAt: Instant?
)
