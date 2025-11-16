package com.vn.fivep.creativeplatform.rewards.api.dto

import com.vn.fivep.creativeplatform.rewards.domain.model.IssuedGiftState
import io.swagger.v3.oas.annotations.media.Schema
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

data class GiftConditionDto(
    @Schema(description = "Applicable service identifiers", example = "[\"STUDIO\", \"AI_WRITER\"]")
    val serviceIds: List<String> = emptyList(),
    val partners: List<GiftConditionPartnerDto> = emptyList(),
    @Schema(description = "Reference id mapping to partner catalog", example = "SKU-12345")
    val refId: String?,
    @Schema(description = "Human readable reference label", example = "Welcome Pack (EN)")
    val refName: String? = null,
    @Schema(description = "Optional note or remark for applying the gift", example = "Only valid for new users")
    val note: String? = null
)

data class GiftConditionPartnerDto(
    val partnerId: UUID,
    val storeIds: List<UUID> = emptyList()
)

data class IssueByPointsRequest(
    val userId: String,
    val partnerId: UUID? = null,
    val storeId: UUID? = null,
    val staffId: UUID? = null,
    val billId: UUID? = null,
    val billAmount: Long? = null
)

data class IssuedGiftResponse(
    val id: UUID,
    val userId: String,
    val campaignId: UUID,
    val giftTypeId: UUID,
    val code: String?,
    val giftName: String?,
    val giftDescription: String?,
    val giftRefId: String?,
    val giftRefName: String?,
    val giftTypeImage: String?,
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
    val condition: GiftConditionDto?
)

data class RedeemGiftRequest(
    val storeId: UUID?,
    val amount: BigDecimal?,
    val partnerId: UUID? = null,
    val staffId: UUID? = null
)

data class RedemptionResponse(
    val id: UUID,
    val issuedGiftId: UUID,
    val storeId: UUID?,
    val partnerId: UUID?,
    val staffId: UUID?,
    val amount: BigDecimal?,
    val createdAt: Instant?
)
