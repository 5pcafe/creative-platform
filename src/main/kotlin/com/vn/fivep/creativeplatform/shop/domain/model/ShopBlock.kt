package com.vn.fivep.creativeplatform.shop.domain.model

import java.time.Instant
import java.util.UUID

enum class BlockFilterCondition {
    CAMPAIGN,
    SERVICE,
    PARTNER
}

enum class BlockStatus {
    DRAFT,
    ACTIVE,
    INACTIVE
}

data class BlockCondition(
    val campaignIds: List<UUID> = emptyList(),
    val serviceIds: List<String> = emptyList(),
    val partnerId: UUID? = null,
    val storeIds: List<UUID> = emptyList()
)

data class ShopBlock(
    val id: UUID? = null,
    val title: String,
    val description: String? = null,
    val priority: Int,
    val status: BlockStatus,
    val filterCondition: BlockFilterCondition,
    val condition: BlockCondition,
    val startAt: Instant?,
    val endAt: Instant?,
    val createdAt: Instant? = null,
    val updatedAt: Instant? = null
)
