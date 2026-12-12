package com.vn.fivep.creativeplatform.backoffice.api.dto

import com.vn.fivep.creativeplatform.rewards.domain.model.IssuedGiftState
import io.swagger.v3.oas.annotations.media.Schema
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

data class IssuedGiftBackofficeResponse(
    val id: UUID,
    val userId: String,
    val campaignId: UUID,
    val giftTypeId: UUID,
    val code: String?,
    val giftName: String?,
    val giftDescription: String?,
    val giftRefId: String?,
    val giftRefName: String?,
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
    val condition: BackofficeGiftConditionDto?,
    val createdAt: Instant?,
    val updatedAt: Instant?
)

data class RedeemIssuedGiftByCodeRequest(
    @Schema(description = "Unique code assigned to the issued gift")
    val code: String,
    @Schema(description = "Store identifier where the gift is redeemed")
    val storeId: UUID?,
    @Schema(description = "Recorded amount for the redemption")
    val amount: BigDecimal?
)

data class RedemptionBackofficeResponse(
    val id: UUID,
    val issuedGiftId: UUID,
    val storeId: UUID?,
    val partnerId: UUID?,
    val staffId: UUID?,
    val amount: BigDecimal?,
    val createdAt: Instant?
)

data class RedeemIssuedGiftByCodeResponse(
    val issuedGift: IssuedGiftBackofficeResponse,
    val redemption: RedemptionBackofficeResponse
)
