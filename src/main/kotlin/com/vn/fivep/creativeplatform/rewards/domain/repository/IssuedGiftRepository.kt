package com.vn.fivep.creativeplatform.rewards.domain.repository

import com.vn.fivep.creativeplatform.rewards.domain.model.IssuedGift
import com.vn.fivep.creativeplatform.rewards.domain.model.IssuedGiftState
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.util.UUID

interface IssuedGiftRepository {
    suspend fun save(issuedGift: IssuedGift): IssuedGift
    suspend fun findById(id: UUID): IssuedGift?
    suspend fun findByCode(code: String): IssuedGift?
    fun findByUser(userId: String, state: IssuedGiftState?): Flow<IssuedGift>
    suspend fun countIssued(userId: String, campaignId: UUID): Long
    suspend fun countAll(): Long
    suspend fun countRedeemedByPartner(partnerId: UUID): Long
    fun findExpiringBefore(now: Instant): Flow<IssuedGift>
    suspend fun search(
        userId: String?,
        issuedGiftId: UUID?,
        code: String?,
        partnerId: UUID?,
        storeId: UUID?,
        page: Int,
        size: Int
    ): PagedResult<IssuedGift>
}
