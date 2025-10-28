package com.vn.fivep.creativeplatform.shop.domain.repository

import com.vn.fivep.creativeplatform.shop.domain.model.ShopBlock
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import java.util.UUID

interface ShopBlockRepository {
    suspend fun save(block: ShopBlock): ShopBlock
    suspend fun findById(id: UUID): ShopBlock?
    suspend fun findPaged(page: Int, size: Int): PagedResult<ShopBlock>
    suspend fun updatePriorities(priorities: Map<UUID, Int>)
}
