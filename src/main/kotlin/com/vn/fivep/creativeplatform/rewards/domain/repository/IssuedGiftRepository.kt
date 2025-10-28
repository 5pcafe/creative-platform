package com.vn.fivep.creativeplatform.rewards.domain.repository

import com.vn.fivep.creativeplatform.rewards.domain.model.IssuedGift
import com.vn.fivep.creativeplatform.rewards.domain.model.IssuedGiftState
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.util.UUID

interface IssuedGiftRepository {
    suspend fun save(issuedGift: IssuedGift): IssuedGift
    suspend fun findById(id: UUID): IssuedGift?
    fun findByUser(userId: String, state: IssuedGiftState?): Flow<IssuedGift>
    suspend fun countIssued(userId: String, campaignId: UUID): Long
    fun findExpiringBefore(now: Instant): Flow<IssuedGift>
}
