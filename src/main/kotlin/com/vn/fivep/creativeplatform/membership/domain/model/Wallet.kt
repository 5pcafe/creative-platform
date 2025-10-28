package com.vn.fivep.creativeplatform.membership.domain.model

import java.time.Instant
import java.util.UUID

data class Wallet(
    val id: UUID? = null,
    val userId: String,
    val availablePoints: Long,
    val redeemedPoints: Long,
    val lifetimeAccrued: Long,
    val createdAt: Instant? = null,
    val updatedAt: Instant? = null
) {

    fun withBalances(
        available: Long,
        redeemed: Long,
        lifetime: Long
    ): Wallet = copy(
        availablePoints = available,
        redeemedPoints = redeemed,
        lifetimeAccrued = lifetime
    )
}
