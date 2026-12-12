package com.vn.fivep.creativeplatform.partner.domain.model

import java.time.Instant
import java.util.UUID

enum class PartnerCapabilityFlag {
    MANAGE_PARTNER,
    MANAGE_STORES,
    MANAGE_STAFF,
    SUBMIT_CAMPAIGN,
    GRANT_POINTS,
    ISSUE_GIFT,
    REDEEM_GIFT
}

data class PartnerCapability(
    val id: UUID? = null,
    val partnerId: UUID,
    val storeId: UUID? = null,
    val flags: Set<PartnerCapabilityFlag> = emptySet(),
    val effectiveAt: Instant = Instant.now(),
    val expiresAt: Instant? = null,
    val createdAt: Instant? = null,
    val updatedAt: Instant? = null
) {
    fun allows(flag: PartnerCapabilityFlag, targetStoreId: UUID? = null, at: Instant = Instant.now()): Boolean {
        if (expiresAt != null && expiresAt.isBefore(at)) return false
        val storeMatch = storeId == null || storeId == targetStoreId
        return storeMatch && flags.contains(flag)
    }

    fun enable(vararg newFlags: PartnerCapabilityFlag): PartnerCapability =
        copy(flags = flags + newFlags)

    fun revoke(vararg disabled: PartnerCapabilityFlag): PartnerCapability =
        copy(flags = flags - disabled.toSet())
}
