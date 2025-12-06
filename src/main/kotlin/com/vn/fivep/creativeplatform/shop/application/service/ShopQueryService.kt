package com.vn.fivep.creativeplatform.shop.application.service

import com.vn.fivep.creativeplatform.shop.application.service.ShopRewardItem
import com.vn.fivep.creativeplatform.shop.domain.model.BlockStatus
import com.vn.fivep.creativeplatform.shop.domain.model.ShopBlock
import com.vn.fivep.creativeplatform.shop.domain.repository.ShopBlockRepository
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.UUID

@Service
class ShopQueryService(
    private val shopBlockRepository: ShopBlockRepository,
    private val shopRewardService: ShopRewardService
) {

    suspend fun getBlocks(
        page: Int,
        size: Int,
        previewSize: Int = DEFAULT_PREVIEW_SIZE
    ): PagedResult<ShopBlockWithItems> {
        val pageSize = size.coerceAtLeast(1)
        val safePage = page.coerceAtLeast(0)
        val pagedBlocks = shopBlockRepository.findPaged(safePage, pageSize)
        val now = Instant.now()
        val activeBlocks = pagedBlocks.items.filter { it.isVisible(now) }
        if (activeBlocks.isEmpty()) {
            return PagedResult(
                items = emptyList(),
                total = 0L,
                page = safePage,
                size = pageSize
            )
        }

        val rewardPool = shopRewardService.loadActiveRewards()
        val blockWithItems = activeBlocks.map { block ->
            val items = shopRewardService.filterItemsByBlock(block, rewardPool).take(previewSize)
            ShopBlockWithItems(block, items)
        }
        return PagedResult(
            items = blockWithItems,
            total = activeBlocks.size.toLong(),
            page = safePage,
            size = pageSize
        )
    }

    suspend fun getBlockDetail(blockId: UUID, page: Int, size: Int): ShopBlockDetail {
        val block = shopBlockRepository.findById(blockId) ?: error("Block not found")
        val rewardPool = shopRewardService.loadActiveRewards()
        val allItems = shopRewardService.filterItemsByBlock(block, rewardPool)
        val total = allItems.size.toLong()
        val pageSize = size.coerceAtLeast(1)
        val safePage = page.coerceAtLeast(0)
        val offset = safePage * pageSize
        val pagedItems = if (offset >= allItems.size) emptyList() else {
            val end = kotlin.math.min(offset + pageSize, allItems.size)
            allItems.subList(offset, end)
        }
        return ShopBlockDetail(
            block = block,
            items = PagedResult(
                items = pagedItems,
                total = total,
                page = safePage,
                size = pageSize
            )
        )
    }

    private fun ShopBlock.isVisible(now: Instant): Boolean {
        if (status != BlockStatus.ACTIVE) return false
        if (startAt != null && now.isBefore(startAt)) return false
        if (endAt != null && now.isAfter(endAt)) return false
        return true
    }

    companion object {
        private const val DEFAULT_PREVIEW_SIZE = 8
    }
}

data class ShopBlockWithItems(
    val block: ShopBlock,
    val items: List<ShopRewardItem>
)

data class ShopBlockDetail(
    val block: ShopBlock,
    val items: PagedResult<ShopRewardItem>
)
