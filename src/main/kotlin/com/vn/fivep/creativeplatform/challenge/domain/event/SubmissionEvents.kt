package com.vn.fivep.creativeplatform.challenge.domain.event

import com.vn.fivep.creativeplatform.challenge.domain.model.Answer
import com.vn.fivep.creativeplatform.shared.domain.event.UserEvent
import java.time.Instant
import java.util.UUID

data class SubmissionStarted(
    val attemptId: UUID,
    val userId: String?,           // phone, nullable if guest
    val questionSetId: UUID,
    val occurredAt: Instant
)

data class SubmissionSubmitted(
    val attemptId: UUID,
    val userId: String?,
    val questionSetId: UUID,
    val answers: List<Answer>,
    val occurredAt: Instant
)

data class SubmissionEvaluated(
    val attemptId: UUID,
    val userId: String?,
    val questionSetId: UUID,
    val membershipPoints: Int,
    val feedback: String,
    val occurredAt: Instant
)



