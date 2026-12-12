package com.vn.fivep.creativeplatform.backoffice.api.dto

import com.vn.fivep.creativeplatform.shop.domain.model.BlockFilterCondition
import com.vn.fivep.creativeplatform.shop.domain.model.BlockStatus
import io.swagger.v3.oas.annotations.media.Schema
import java.time.Instant
import java.util.UUID

data class ShopBlockResponse(
    val id: UUID,
    val title: String,
    val description: String?,
    val priority: Int,
    val status: BlockStatus,
    val filterCondition: BlockFilterCondition,
    val campaignIds: List<UUID>,
    val serviceIds: List<String>,
    val partnerId: UUID?,
    val storeIds: List<UUID>,
    val startAt: Instant?,
    val endAt: Instant?,
    val updatedAt: Instant?
)

data class CreateShopBlockRequest(
    @Schema(description = "Block title shown on client", example = "Popular Rewards")
    val title: String,
    val description: String? = null,
    @Schema(description = "Display priority (lower first). If omitted, appended to the end.")
    val priority: Int? = null,
    val status: BlockStatus = BlockStatus.DRAFT,
    val filterCondition: BlockFilterCondition,
    val campaignIds: List<UUID> = emptyList(),
    val serviceIds: List<String> = emptyList(),
    val partnerId: UUID? = null,
    val storeIds: List<UUID> = emptyList(),
    val startAt: Instant? = null,
    val endAt: Instant? = null
)

data class ShopBlockOrderItem(
    val blockId: UUID,
    val priority: Int
)

data class UpdateShopBlockOrderRequest(
    val items: List<ShopBlockOrderItem>
)

data class UpdateShopBlockStatusRequest(
    val status: BlockStatus
)

data class UpdateShopBlockRequest(
    val title: String,
    val description: String? = null,
    val priority: Int? = null,
    val filterCondition: BlockFilterCondition,
    val campaignIds: List<UUID> = emptyList(),
    val serviceIds: List<String> = emptyList(),
    val partnerId: UUID? = null,
    val storeIds: List<UUID> = emptyList(),
    val startAt: Instant? = null,
    val endAt: Instant? = null
)
