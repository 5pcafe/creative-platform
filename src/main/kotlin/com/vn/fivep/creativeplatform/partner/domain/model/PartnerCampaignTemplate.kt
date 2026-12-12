package com.vn.fivep.creativeplatform.partner.domain.model

import com.vn.fivep.creativeplatform.rewards.domain.model.CampaignSource
import com.vn.fivep.creativeplatform.rewards.domain.model.CampaignStatus
import com.vn.fivep.creativeplatform.rewards.domain.model.GiftCondition
import com.vn.fivep.creativeplatform.rewards.domain.model.GiftExpiryType
import com.vn.fivep.creativeplatform.rewards.domain.model.GiftKind
import java.time.Instant

data class PartnerGiftTemplate(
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

data class PartnerCampaignTemplate(
    val name: String,
    val source: CampaignSource,
    val startAt: Instant?,
    val endAt: Instant?,
    val perUserLimit: Int?,
    val status: CampaignStatus,
    val totalStock: Long?,
    val price: Long,
    val giftExpiryType: GiftExpiryType?,
    val giftExpiryValue: Long?
)
