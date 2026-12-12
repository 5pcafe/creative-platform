package com.vn.fivep.creativeplatform.shop.api.dto

import com.vn.fivep.creativeplatform.shop.domain.model.BlockFilterCondition
import com.vn.fivep.creativeplatform.shop.domain.model.BlockStatus
import com.vn.fivep.creativeplatform.rewards.domain.model.CampaignSource
import com.vn.fivep.creativeplatform.rewards.domain.model.CampaignStatus
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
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

data class ShopRewardItemResponse(
    val campaignId: UUID,
    val campaignName: String,
    val giftTypeId: UUID,
    val giftTypeName: String,
    val giftTypeDescription: String?,
    val giftTypeRefId: String?,
    val giftTypeRefName: String?,
    val image: String?,
    val price: Long,
    val totalStock: Long?,
    val totalClaimed: Long,
    val status: CampaignStatus,
    val source: CampaignSource,
    val startAt: Instant?,
    val endAt: Instant?,
    val serviceIds: List<String>
)

data class ShopBlockWithItemsResponse(
    val block: ShopBlockResponse,
    val items: List<ShopRewardItemResponse>
)

data class ShopBlockDetailResponse(
    val block: ShopBlockResponse,
    val items: PagedResult<ShopRewardItemResponse>
)
