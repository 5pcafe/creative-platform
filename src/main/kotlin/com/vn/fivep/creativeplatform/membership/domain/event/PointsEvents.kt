package com.vn.fivep.creativeplatform.membership.domain.event

import java.time.Instant
import java.util.UUID

data class PointsEarnRequested(
    val userId: String,
    val points: Int,
    val reason: String,
    val occurredAt: Instant,
    val correlationId: UUID?
)

data class PointsEarned(
    val userId: String,
    val points: Int,
    val reason: String,
    val occurredAt: Instant,
    val correlationId: UUID?
)

data class PointsSpentAuthorized(
    val userId: String,
    val points: Int,
    val reason: String,
    val occurredAt: Instant,
    val correlationId: UUID?
)

data class PointsSpentCommitted(
    val userId: String,
    val points: Int,
    val reason: String,
    val occurredAt: Instant,
    val correlationId: UUID?
)

data class PointsRefunded(
    val userId: String,
    val points: Int,
    val reason: String,
    val occurredAt: Instant,
    val correlationId: UUID?
)
