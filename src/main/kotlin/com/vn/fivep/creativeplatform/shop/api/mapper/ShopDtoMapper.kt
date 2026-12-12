package com.vn.fivep.creativeplatform.shop.api.mapper

import com.vn.fivep.creativeplatform.shop.api.dto.ShopBlockDetailResponse
import com.vn.fivep.creativeplatform.shop.api.dto.ShopBlockResponse
import com.vn.fivep.creativeplatform.shop.api.dto.ShopBlockWithItemsResponse
import com.vn.fivep.creativeplatform.shop.api.dto.ShopRewardItemResponse
import com.vn.fivep.creativeplatform.shop.application.service.ShopBlockDetail
import com.vn.fivep.creativeplatform.shop.application.service.ShopBlockWithItems
import com.vn.fivep.creativeplatform.shop.application.service.ShopRewardItem
import com.vn.fivep.creativeplatform.shop.domain.model.ShopBlock
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult

fun ShopBlock.toResponse(): ShopBlockResponse =
    ShopBlockResponse(
        id = id ?: error("Block missing id"),
        title = title,
        description = description,
        priority = priority,
        status = status,
        filterCondition = filterCondition,
        campaignIds = condition.campaignIds,
        serviceIds = condition.serviceIds,
        partnerId = condition.partnerId,
        storeIds = condition.storeIds,
        startAt = startAt,
        endAt = endAt,
        updatedAt = updatedAt
    )

fun ShopRewardItem.toResponse(): ShopRewardItemResponse =
    ShopRewardItemResponse(
        campaignId = campaign.id ?: error("Campaign missing id"),
        campaignName = campaign.name,
        giftTypeId = giftType.id ?: error("Gift type missing id"),
        giftTypeName = giftType.name,
        giftTypeDescription = giftType.description,
        giftTypeRefId = giftType.condition.refId,
        giftTypeRefName = giftType.condition.refName,
        image = giftType.image,
        price = campaign.price,
        totalStock = campaign.totalStock,
        totalClaimed = campaign.totalClaimed,
        status = campaign.status,
        source = campaign.source,
        startAt = campaign.startAt,
        endAt = campaign.endAt,
        serviceIds = giftType.condition.serviceIds
    )

fun ShopBlockWithItems.toResponse(): ShopBlockWithItemsResponse =
    ShopBlockWithItemsResponse(
        block = block.toResponse(),
        items = items.map { it.toResponse() }
    )

fun ShopBlockDetail.toResponse(): ShopBlockDetailResponse =
    ShopBlockDetailResponse(
        block = block.toResponse(),
        items = items.mapItems(ShopRewardItem::toResponse)
    )

private fun <T, R> PagedResult<T>.mapItems(mapper: (T) -> R): PagedResult<R> =
    PagedResult(
        items = items.map(mapper),
        total = total,
        page = page,
        size = size
    )
