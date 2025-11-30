package com.vn.fivep.creativeplatform.rewards.domain.model

import java.time.Instant
import java.util.UUID

data class Campaign(
    val id: UUID? = null,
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
    val giftExpiryValue: Long? = null,
    val totalClaimed: Long = 0,
    val createdAt: Instant? = null,
    val updatedAt: Instant? = null
) {
    fun isActive(now: Instant = Instant.now()): Boolean {
        if (status != CampaignStatus.ACTIVE) return false
        if (startAt != null && now.isBefore(startAt)) return false
        if (endAt != null && now.isAfter(endAt)) return false
        return true
    }

    fun canIssueMore(): Boolean =
        totalStock == null || totalClaimed < totalStock

    fun incrementClaimed(): Campaign =
        copy(totalClaimed = totalClaimed + 1)

    fun resolveGiftExpiry(issuedAt: Instant): Instant? =
        when (giftExpiryType) {
            GiftExpiryType.FIXED_TIME -> giftExpiryValue?.let(Instant::ofEpochMilli)
            GiftExpiryType.AFTER_ISSUED -> giftExpiryValue?.let { issuedAt.plusMillis(it) }
            null -> endAt
        }
}
