package com.vn.fivep.creativeplatform.rewards.application.service

import com.vn.fivep.creativeplatform.rewards.domain.model.CampaignSource
import com.vn.fivep.creativeplatform.rewards.domain.model.CampaignStatus
import com.vn.fivep.creativeplatform.rewards.domain.model.GiftCondition
import com.vn.fivep.creativeplatform.rewards.domain.model.GiftKind
import com.vn.fivep.creativeplatform.rewards.domain.model.GiftExpiryType
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

data class GiftTypeCommand(
    val name: String,
    val description: String?,
    val code: String,
    val kind: GiftKind,
    val image: String?,
    val condition: GiftCondition,
    val discountMaxAmount: Long? = null,
    val discountPercent: Int? = null,
    val minBillAmount: Long? = null,
    val userGuide: String? = null
)

data class CampaignCommand(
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
    val giftExpiryType: GiftExpiryType?,
    val giftExpiryValue: Long?
)

data class IssueByPointsCommand(
    val userId: String,
    val campaignId: UUID,
    val partnerId: UUID? = null,
    val storeId: UUID? = null,
    val staffId: UUID? = null,
    val billId: UUID? = null,
    val billAmount: Long? = null
)

data class RedeemGiftCommand(
    val issuedGiftId: UUID,
    val storeId: UUID?,
    val amount: BigDecimal?,
    val partnerId: UUID? = null,
    val staffId: UUID? = null
)

data class RedeemGiftByCodeCommand(
    val code: String,
    val storeId: UUID?,
    val amount: BigDecimal?,
    val partnerId: UUID? = null,
    val staffId: UUID? = null
)
