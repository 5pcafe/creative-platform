package com.vn.fivep.creativeplatform.membership.api.dto

import io.swagger.v3.oas.annotations.media.Schema
import java.time.Instant
import java.util.UUID

data class WalletResponse(
    @Schema(description = "Wallet identifier")
    val id: UUID,

    @Schema(description = "Owner user id")
    val userId: String,

    @Schema(description = "Spendable balance")
    val availablePoints: Long,

    @Schema(description = "Total points spent so far")
    val redeemedPoints: Long,

    @Schema(description = "Lifetime accrued points")
    val lifetimeAccrued: Long,

    @Schema(description = "Last updated timestamp")
    val updatedAt: Instant?
)
