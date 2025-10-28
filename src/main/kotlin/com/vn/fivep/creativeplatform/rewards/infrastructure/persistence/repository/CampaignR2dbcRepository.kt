package com.vn.fivep.creativeplatform.rewards.infrastructure.persistence.repository

import com.vn.fivep.creativeplatform.rewards.infrastructure.persistence.entity.CampaignEntity
import kotlinx.coroutines.flow.Flow
import org.springframework.data.r2dbc.repository.Query
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import java.time.Instant
import java.util.UUID

interface CampaignR2dbcRepository : CoroutineCrudRepository<CampaignEntity, UUID> {

    @Query("select * from campaigns order by updated_at desc limit :limit offset :offset")
    fun findPaged(limit: Int, offset: Int): Flow<CampaignEntity>

    @Query("select count(*) from campaigns")
    suspend fun countAll(): Long

    @Query(
        """
        select * from campaigns
        where id = :id
          and status = 'ACTIVE'
          and (start_at is null or start_at <= :now)
          and (end_at is null or end_at >= :now)
        """
    )
    suspend fun findActiveById(id: UUID, now: Instant): CampaignEntity?
}
