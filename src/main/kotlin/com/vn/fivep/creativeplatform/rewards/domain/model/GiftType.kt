package com.vn.fivep.creativeplatform.rewards.domain.model

import java.time.Instant
import java.util.UUID

data class GiftType(
    val id: UUID? = null,
    val name: String,
    val description: String?,
    val code: String,
    val refName: String?,
    val kind: GiftKind,
    val image: String? = null,
    val condition: GiftCondition,
    val createdAt: Instant? = null,
    val updatedAt: Instant? = null
)
