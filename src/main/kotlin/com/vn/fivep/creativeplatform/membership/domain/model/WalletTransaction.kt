package com.vn.fivep.creativeplatform.membership.domain.model

import java.time.Instant
import java.util.UUID

data class WalletTransaction(
    val id: UUID? = null,
    val walletId: UUID,
    val type: WalletTransactionType,
    val points: Long,
    val reason: String,
    val correlationId: UUID?,
    val createdAt: Instant? = null,
    val updatedAt: Instant? = null
)
