package com.vn.fivep.creativeplatform.shop.application.service

import com.vn.fivep.creativeplatform.shop.domain.model.BlockCondition
import com.vn.fivep.creativeplatform.shop.domain.model.BlockStatus
import com.vn.fivep.creativeplatform.shop.domain.model.ShopBlock
import com.vn.fivep.creativeplatform.shop.domain.repository.ShopBlockRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ShopAdminService(
    private val shopBlockRepository: ShopBlockRepository
) {

    @Transactional
    suspend fun createBlock(command: CreateShopBlockCommand): ShopBlock {
        val block = ShopBlock(
            title = command.title,
            description = command.description,
            priority = command.priority ?: DEFAULT_PRIORITY_SENTINEL,
            status = command.status,
            filterCondition = command.filterCondition,
            condition = BlockCondition(
                campaignIds = command.campaignIds,
                serviceIds = command.serviceIds
            ),
            startAt = command.startAt,
            endAt = command.endAt
        )
        return shopBlockRepository.save(block)
    }

    @Transactional
    suspend fun reorderBlocks(command: ReorderShopBlocksCommand) {
        shopBlockRepository.updatePriorities(command.priorities)
    }

    companion object {
        const val DEFAULT_PRIORITY_SENTINEL = -1
    }
}
