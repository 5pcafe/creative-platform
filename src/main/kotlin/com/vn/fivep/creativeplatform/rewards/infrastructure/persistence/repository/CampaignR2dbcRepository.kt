package com.vn.fivep.creativeplatform.rewards.infrastructure.persistence.repository

import com.vn.fivep.creativeplatform.rewards.domain.model.CampaignStatus
import com.vn.fivep.creativeplatform.rewards.infrastructure.persistence.entity.CampaignEntity
import kotlinx.coroutines.flow.Flow
import org.springframework.data.r2dbc.repository.Query
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import java.time.Instant
import java.util.UUID

interface CampaignR2dbcRepository : CoroutineCrudRepository<CampaignEntity, UUID> {

    @Query("select * from campaigns order by updated_at desc limit :limit offset :offset")
    fun findPaged(limit: Int, offset: Int): Flow<CampaignEntity>

    @Query(
        """
        select * from campaigns
        where partner_id = :partnerId
          and (:status is null or status = :status)
          and (:name is null or lower(name) like lower(concat('%', :name, '%')))
        order by updated_at desc
        limit :limit offset :offset
        """
    )
    fun findPagedByPartner(
        partnerId: UUID,
        status: CampaignStatus?,
        name: String?,
        limit: Int,
        offset: Int
    ): Flow<CampaignEntity>

    @Query("select count(*) from campaigns")
    suspend fun countAll(): Long

    @Query(
        """
        select count(*) from campaigns
        where partner_id = :partnerId
          and (:status is null or status = :status)
          and (:name is null or lower(name) like lower(concat('%', :name, '%')))
        """
    )
    suspend fun countByPartner(partnerId: UUID, status: CampaignStatus?, name: String?): Long

    @Query(
        """
        select * from campaigns
        where status = 'ACTIVE'
          and (start_at is null or start_at <= :now)
          and (end_at is null or end_at >= :now)
        order by updated_at desc
        """
    )
    fun findAllActive(now: Instant): Flow<CampaignEntity>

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

    @Query(
        """
        select * from campaigns
        where status = 'DRAFT'
          and start_at is not null
          and start_at <= :now
        """
    )
    fun findStartingBefore(now: Instant): Flow<CampaignEntity>

    @Query(
        """
        select * from campaigns
        where status = 'ACTIVE'
          and end_at is not null
          and end_at <= :now
        """
    )
    fun findEndingBefore(now: Instant): Flow<CampaignEntity>
}
