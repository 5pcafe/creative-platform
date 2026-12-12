package com.vn.fivep.creativeplatform.rewards.domain.model

import java.time.Instant
import java.util.UUID

data class IssuedGift(
    val id: UUID? = null,
    val userId: String,
    val campaignId: UUID,
    val giftTypeId: UUID,
    val code: String?,
    val giftName: String? = null,
    val giftDescription: String? = null,
    val giftRefId: String? = null,
    val giftRefName: String? = null,
    val imageUrl: String? = null,
    val state: IssuedGiftState,
    val issuedAt: Instant,
    val activatedAt: Instant?,
    val redeemedAt: Instant?,
    val expiresAt: Instant?,
    val partnerId: UUID?,
    val storeId: UUID?,
    val staffId: UUID?,
    val billId: UUID?,
    val billAmount: Long?,
    val conditionSnapshot: GiftCondition?,
    val createdAt: Instant? = null,
    val updatedAt: Instant? = null
) {
    fun withState(
        newState: IssuedGiftState,
        activated: Instant? = activatedAt,
        redeemed: Instant? = redeemedAt,
        expires: Instant? = expiresAt,
        store: UUID? = storeId
    ): IssuedGift = copy(
        state = newState,
        activatedAt = activated,
        redeemedAt = redeemed,
        expiresAt = expires,
        storeId = store
    )
}
