package com.vn.fivep.creativeplatform.rewards.infrastructure.persistence.repository

import com.vn.fivep.creativeplatform.rewards.infrastructure.persistence.entity.GiftTypeEntity
import kotlinx.coroutines.flow.Flow
import org.springframework.data.r2dbc.repository.Query
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import java.util.UUID

interface GiftTypeR2dbcRepository : CoroutineCrudRepository<GiftTypeEntity, UUID> {

    suspend fun findByCode(code: String): GiftTypeEntity?

    @Query("select * from gift_types order by updated_at desc limit :limit offset :offset")
    fun findPaged(limit: Int, offset: Int): Flow<GiftTypeEntity>

    @Query("select count(*) from gift_types")
    suspend fun countAll(): Long

    @Query("select * from gift_types where id in (:ids)")
    fun findAllByIds(ids: Collection<UUID>): Flow<GiftTypeEntity>
}
