package com.vn.fivep.creativeplatform.partner.domain.model

import java.time.Instant
import java.util.UUID
import kotlin.math.floor
import kotlin.math.max

enum class PartnerPointPolicyStatus {
    ACTIVE,
    INACTIVE
}

data class PartnerPointPolicy(
    val id: UUID? = null,
    val partnerId: UUID,
    val storeId: UUID? = null,
    val minBillAmount: Long = 0,
    val stepAmount: Long = 1000,
    val pointPerStep: Long = 10,
    val multiplier: Double = 1.0,
    val maxPointsPerBill: Long? = null,
    val status: PartnerPointPolicyStatus = PartnerPointPolicyStatus.ACTIVE,
    val createdAt: Instant? = null,
    val updatedAt: Instant? = null
) {
    fun calculatePoints(amount: Long): Long {
        if (status != PartnerPointPolicyStatus.ACTIVE) return 0
        if (amount < minBillAmount || stepAmount <= 0 || pointPerStep <= 0) return 0
        val steps = floor(amount.toDouble() / stepAmount).toLong()
        if (steps <= 0) return 0
        val rawPoints = max(0, steps * pointPerStep)
        val result = floor(rawPoints * multiplier).toLong()
        return maxPointsPerBill?.let { min -> min.coerceAtMost(result) } ?: result
    }
}
