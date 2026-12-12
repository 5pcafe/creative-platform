package com.vn.fivep.creativeplatform.rewards.infrastructure.persistence.repository

import com.vn.fivep.creativeplatform.rewards.infrastructure.persistence.entity.IssuedGiftEntity
import kotlinx.coroutines.flow.Flow
import org.springframework.data.r2dbc.repository.Query
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import java.time.Instant
import java.util.UUID

interface IssuedGiftR2dbcRepository : CoroutineCrudRepository<IssuedGiftEntity, UUID> {

    @Query("select * from issued_gifts where user_id = :userId order by issued_at desc")
    fun findByUser(userId: String): Flow<IssuedGiftEntity>

    @Query("select * from issued_gifts where user_id = :userId and state = :state order by issued_at desc")
    fun findByUserAndState(userId: String, state: String): Flow<IssuedGiftEntity>

    @Query("select * from issued_gifts where code = :code limit 1")
    suspend fun findByCode(code: String): IssuedGiftEntity?

    @Query("select count(*) from issued_gifts where user_id = :userId and campaign_id = :campaignId")
    suspend fun countIssued(userId: String, campaignId: UUID): Long

    @Query("select count(*) from issued_gifts")
    suspend fun countAll(): Long

    @Query("select count(*) from issued_gifts where partner_id = :partnerId and state = 'REDEEMED'")
    suspend fun countRedeemedByPartner(partnerId: UUID): Long

    @Query(
        """
        select * from issued_gifts 
        where expires_at is not null 
          and expires_at <= :now 
          and state in ('ISSUED','ACTIVATED')
        """
    )
    fun findExpiringBefore(now: Instant): Flow<IssuedGiftEntity>

    @Query(
        """
        select * from issued_gifts
        where (:userId is null or user_id = :userId)
          and (:issuedGiftId is null or id = :issuedGiftId)
          and (:code is null or code = :code)
          and (:partnerId is null or partner_id = :partnerId)
          and (:storeId is null or store_id = :storeId)
        order by issued_at desc
        limit :limit offset :offset
        """
    )
    fun search(
        userId: String?,
        issuedGiftId: UUID?,
        code: String?,
        partnerId: UUID?,
        storeId: UUID?,
        limit: Int,
        offset: Int
    ): Flow<IssuedGiftEntity>

    @Query(
        """
        select count(*) from issued_gifts
        where (:userId is null or user_id = :userId)
          and (:issuedGiftId is null or id = :issuedGiftId)
          and (:code is null or code = :code)
          and (:partnerId is null or partner_id = :partnerId)
          and (:storeId is null or store_id = :storeId)
        """
    )
    suspend fun countSearch(
        userId: String?,
        issuedGiftId: UUID?,
        code: String?,
        partnerId: UUID?,
        storeId: UUID?
    ): Long
}
