package com.vn.fivep.creativeplatform.rewards.domain.model

import java.time.Instant
import java.util.UUID

data class GiftType(
    val id: UUID? = null,
    val name: String,
    val description: String?,
    val code: String,
    val kind: GiftKind,
    val image: String? = null,
    val condition: GiftCondition,
    val discountMaxAmount: Long? = null,
    val discountPercent: Int? = null,
    val minBillAmount: Long? = null,
    val userGuide: String? = null,
    val createdAt: Instant? = null,
    val updatedAt: Instant? = null
)
