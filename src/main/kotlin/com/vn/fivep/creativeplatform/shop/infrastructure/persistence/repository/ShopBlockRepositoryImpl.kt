package com.vn.fivep.creativeplatform.shop.infrastructure.persistence.repository

import com.vn.fivep.creativeplatform.shop.domain.model.ShopBlock
import com.vn.fivep.creativeplatform.shop.domain.repository.ShopBlockRepository
import com.vn.fivep.creativeplatform.shop.infrastructure.persistence.mapper.ShopBlockMapper
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

@Repository
class ShopBlockRepositoryImpl(
    private val shopBlockR2dbcRepository: ShopBlockR2dbcRepository
) : ShopBlockRepository {

    @Transactional
    override suspend fun save(block: ShopBlock): ShopBlock {
        val finalPriority = if (block.priority < 0) {
            val currentMax = shopBlockR2dbcRepository.findMaxPriority() ?: -1
            currentMax + 1
        } else block.priority

        val saved = shopBlockR2dbcRepository.save(
            ShopBlockMapper.toEntity(block.copy(priority = finalPriority))
                .also { entity -> entity.updatedAt = Instant.now() }
        )
        return ShopBlockMapper.toDomain(saved)
    }

    override suspend fun findById(id: UUID): ShopBlock? =
        shopBlockR2dbcRepository.findById(id)?.let(ShopBlockMapper::toDomain)

    override suspend fun findPaged(page: Int, size: Int): PagedResult<ShopBlock> {
        val limit = size.coerceAtLeast(1)
        val offset = page.coerceAtLeast(0) * limit
        val items = shopBlockR2dbcRepository.findPaged(limit, offset)
            .map(ShopBlockMapper::toDomain)
            .toList()
        val total = shopBlockR2dbcRepository.countAll()
        return PagedResult(
            items = items,
            total = total,
            page = page,
            size = limit
        )
    }

    @Transactional
    override suspend fun updatePriorities(priorities: Map<UUID, Int>) {
        priorities.forEach { (blockId, priority) ->
            shopBlockR2dbcRepository.updatePriority(blockId, priority)
        }
    }
}
