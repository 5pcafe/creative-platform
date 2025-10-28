package com.vn.fivep.creativeplatform.backoffice.api.mapper

import com.vn.fivep.creativeplatform.backoffice.api.dto.CreateShopBlockRequest
import com.vn.fivep.creativeplatform.backoffice.api.dto.ShopBlockResponse
import com.vn.fivep.creativeplatform.backoffice.api.dto.ShopBlockOrderItem
import com.vn.fivep.creativeplatform.shop.application.service.CreateShopBlockCommand
import com.vn.fivep.creativeplatform.shop.application.service.ReorderShopBlocksCommand
import com.vn.fivep.creativeplatform.shop.domain.model.ShopBlock

fun CreateShopBlockRequest.toCommand(): CreateShopBlockCommand =
    CreateShopBlockCommand(
        title = title,
        description = description,
        priority = priority,
        status = status,
        filterCondition = filterCondition,
        campaignIds = campaignIds,
        serviceIds = serviceIds,
        startAt = startAt,
        endAt = endAt
    )

fun List<ShopBlockOrderItem>.toCommand(): ReorderShopBlocksCommand =
    ReorderShopBlocksCommand(
        priorities = associate { it.blockId to it.priority }
    )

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
        startAt = startAt,
        endAt = endAt,
        updatedAt = updatedAt
    )
