package com.vn.fivep.creativeplatform.rewards.domain.repository

import com.vn.fivep.creativeplatform.rewards.domain.model.Campaign
import com.vn.fivep.creativeplatform.rewards.domain.model.CampaignStatus
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.util.UUID

interface CampaignRepository {
    suspend fun save(campaign: Campaign): Campaign
    suspend fun findById(id: UUID): Campaign?
    suspend fun list(page: Int, size: Int): PagedResult<Campaign>
    suspend fun listByPartner(
        partnerId: UUID,
        page: Int,
        size: Int,
        name: String?,
        status: CampaignStatus?
    ): PagedResult<Campaign>
    suspend fun findAllActive(now: Instant): List<Campaign>
    suspend fun findActiveById(id: UUID, now: Instant): Campaign?
    fun findStartingBefore(now: Instant): Flow<Campaign>
    fun findEndingBefore(now: Instant): Flow<Campaign>
}
