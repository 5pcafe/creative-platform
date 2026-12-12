package com.vn.fivep.creativeplatform.shop.application.service

import com.vn.fivep.creativeplatform.shop.domain.model.BlockCondition
import com.vn.fivep.creativeplatform.shop.domain.model.BlockStatus
import com.vn.fivep.creativeplatform.shop.domain.model.ShopBlock
import com.vn.fivep.creativeplatform.shop.domain.repository.ShopBlockRepository
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class ShopAdminService(
    private val shopBlockRepository: ShopBlockRepository
) {

    suspend fun listBlocks(page: Int, size: Int): PagedResult<ShopBlock> =
        shopBlockRepository.findPaged(page, size)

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
                serviceIds = command.serviceIds,
                partnerId = command.partnerId,
                storeIds = command.storeIds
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

    @Transactional
    suspend fun updateBlock(command: UpdateShopBlockCommand): ShopBlock? {
        val existing = shopBlockRepository.findById(command.id) ?: return null
        val updated = existing.copy(
            title = command.title,
            description = command.description,
            priority = command.priority ?: existing.priority,
            filterCondition = command.filterCondition,
            condition = BlockCondition(
                campaignIds = command.campaignIds,
                serviceIds = command.serviceIds,
                partnerId = command.partnerId,
                storeIds = command.storeIds
            ),
            startAt = command.startAt,
            endAt = command.endAt
        )
        return shopBlockRepository.save(updated)
    }

    @Transactional
    suspend fun updateBlockStatus(blockId: UUID, status: BlockStatus): ShopBlock? {
        val existing = shopBlockRepository.findById(blockId) ?: return null
        val updated = existing.copy(status = status)
        return shopBlockRepository.save(updated)
    }

    companion object {
        const val DEFAULT_PRIORITY_SENTINEL = -1
    }
}
