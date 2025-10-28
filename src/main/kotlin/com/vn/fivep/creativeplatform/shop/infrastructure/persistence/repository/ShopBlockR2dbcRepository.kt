package com.vn.fivep.creativeplatform.shop.infrastructure.persistence.repository

import com.vn.fivep.creativeplatform.shop.infrastructure.persistence.entity.ShopBlockEntity
import kotlinx.coroutines.flow.Flow
import org.springframework.data.r2dbc.repository.Query
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import java.util.UUID

interface ShopBlockR2dbcRepository : CoroutineCrudRepository<ShopBlockEntity, UUID> {

    @Query(
        """
        select * from shop_blocks 
        order by priority asc, created_at desc
        limit :limit offset :offset
        """
    )
    fun findPaged(limit: Int, offset: Int): Flow<ShopBlockEntity>

    @Query("select count(*) from shop_blocks")
    suspend fun countAll(): Long

    @Query("select coalesce(max(priority), -1) from shop_blocks")
    suspend fun findMaxPriority(): Int?

    @Query(
        """
        update shop_blocks 
        set priority = :priority, updated_at = now()
        where id = :blockId
        """
    )
    suspend fun updatePriority(blockId: UUID, priority: Int)
}
