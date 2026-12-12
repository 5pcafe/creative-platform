package com.vn.fivep.creativeplatform.rewards.domain.event

import com.vn.fivep.creativeplatform.rewards.domain.model.IssuedGiftState
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

data class GiftIssued(
    val issuedGiftId: UUID,
    val userId: String,
    val campaignId: UUID,
    val giftTypeId: UUID,
    val partnerId: UUID?,
    val storeId: UUID?,
    val staffId: UUID?,
    val billId: UUID?,
    val billAmount: Long?,
    val state: IssuedGiftState,
    val occurredAt: Instant,
    val correlationId: UUID?
)

data class GiftActivated(
    val issuedGiftId: UUID,
    val userId: String,
    val occurredAt: Instant
)

data class GiftRedeemed(
    val issuedGiftId: UUID,
    val userId: String,
    val storeId: UUID?,
    val partnerId: UUID?,
    val staffId: UUID?,
    val amount: BigDecimal?,
    val occurredAt: Instant
)

data class GiftExpired(
    val issuedGiftId: UUID,
    val userId: String,
    val occurredAt: Instant
)

data class GiftRevoked(
    val issuedGiftId: UUID,
    val userId: String,
    val partnerId: UUID?,
    val reason: String,
    val occurredAt: Instant,
    val correlationId: UUID?
)
