package com.vn.fivep.creativeplatform.backoffice.api.dto

import com.vn.fivep.creativeplatform.rewards.domain.model.CampaignSource
import com.vn.fivep.creativeplatform.rewards.domain.model.CampaignStatus
import com.vn.fivep.creativeplatform.rewards.domain.model.GiftExpiryType
import com.vn.fivep.creativeplatform.rewards.domain.model.GiftKind
import io.swagger.v3.oas.annotations.media.Schema
import java.time.Instant
import java.util.UUID

data class BackofficeGiftConditionDto(
    @Schema(description = "Applicable service identifiers", example = "[\"STUDIO\", \"AI_WRITER\"]")
    val serviceIds: List<String> = emptyList(),
    val partners: List<BackofficeGiftConditionPartnerDto> = emptyList(),
    @Schema(description = "Reference id mapping to partner catalog", example = "SKU-12345")
    val refId: String?,
    @Schema(description = "Human readable reference label", example = "Welcome Pack EN")
    val refName: String? = null,
    @Schema(description = "Optional note or remark for applying the gift", example = "Only valid for new users")
    val note: String? = null
)

data class BackofficeGiftConditionPartnerDto(
    val partnerId: UUID,
    val storeIds: List<UUID> = emptyList()
)

data class GiftTypeRequest(
    @Schema(description = "Display name for the gift type", example = "Welcome Pack")
    val name: String,
    @Schema(description = "Short marketing description", example = "Welcome reward for onboarding")
    val description: String?,
    @Schema(description = "Unique gift type code", example = "WELCOME10")
    val code: String,
    @Schema(description = "Type of reward")
    val kind: GiftKind,
    @Schema(description = "URL pointing to the gift type illustration")
    val image: String?,
    val condition: BackofficeGiftConditionDto,
    val discountMaxAmount: Long? = null,
    val discountPercent: Int? = null,
    val minBillAmount: Long? = null,
    val userGuide: String? = null
)

data class GiftTypeResponse(
    val id: UUID,
    val name: String,
    val description: String?,
    val code: String,
    val kind: GiftKind,
    val image: String?,
    val condition: BackofficeGiftConditionDto,
    val discountMaxAmount: Long?,
    val discountPercent: Int?,
    val minBillAmount: Long?,
    val userGuide: String?,
    val updatedAt: Instant?
)

data class CampaignRequest(
    val giftTypeId: UUID,
    val name: String,
    val source: CampaignSource,
    val partnerId: UUID? = null,
    val startAt: Instant?,
    val endAt: Instant?,
    val perUserLimit: Int?,
    val status: CampaignStatus,
    val totalStock: Long?,
    val price: Long,
    val giftExpiryType: GiftExpiryType? = null,
    val giftExpiryValue: Long? = null
)

data class CampaignResponse(
    val id: UUID,
    val giftTypeId: UUID,
    val name: String,
    val source: CampaignSource,
    val partnerId: UUID?,
    val startAt: Instant?,
    val endAt: Instant?,
    val perUserLimit: Int?,
    val status: CampaignStatus,
    val totalStock: Long?,
    val price: Long,
    val giftExpiryType: GiftExpiryType?,
    val giftExpiryValue: Long?,
    val totalClaimed: Long,
    val updatedAt: Instant?
)

data class GiftTypeBatchRequest(
    val items: List<GiftTypeRequest>
)

data class CampaignBatchRequest(
    val items: List<CampaignRequest>
)
