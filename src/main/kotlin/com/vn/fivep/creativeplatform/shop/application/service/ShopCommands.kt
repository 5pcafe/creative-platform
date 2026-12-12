package com.vn.fivep.creativeplatform.shop.application.service

import com.vn.fivep.creativeplatform.shop.domain.model.BlockFilterCondition
import com.vn.fivep.creativeplatform.shop.domain.model.BlockStatus
import java.time.Instant
import java.util.UUID

data class CreateShopBlockCommand(
    val title: String,
    val description: String?,
    val priority: Int?,
    val status: BlockStatus,
    val filterCondition: BlockFilterCondition,
    val campaignIds: List<UUID>,
    val serviceIds: List<String>,
    val partnerId: UUID?,
    val storeIds: List<UUID>,
    val startAt: Instant?,
    val endAt: Instant?
)

data class ReorderShopBlocksCommand(
    val priorities: Map<UUID, Int>
)

data class UpdateShopBlockCommand(
    val id: UUID,
    val title: String,
    val description: String?,
    val priority: Int?,
    val filterCondition: BlockFilterCondition,
    val campaignIds: List<UUID>,
    val serviceIds: List<String>,
    val partnerId: UUID?,
    val storeIds: List<UUID>,
    val startAt: Instant?,
    val endAt: Instant?
)
