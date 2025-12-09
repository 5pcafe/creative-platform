package com.vn.fivep.creativeplatform.rewards.infrastructure.persistence.repository

import com.vn.fivep.creativeplatform.rewards.domain.model.Campaign
import com.vn.fivep.creativeplatform.rewards.domain.model.CampaignStatus
import com.vn.fivep.creativeplatform.rewards.domain.repository.CampaignRepository
import com.vn.fivep.creativeplatform.rewards.infrastructure.persistence.mapper.CampaignMapper
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

@Repository
class CampaignRepositoryImpl(
    private val campaignR2dbcRepository: CampaignR2dbcRepository
) : CampaignRepository {

    @Transactional
    override suspend fun save(campaign: Campaign): Campaign {
        val saved = campaignR2dbcRepository.save(
            CampaignMapper.toEntity(campaign)
                .also { entity -> entity.updatedAt = Instant.now() }
        )
        return CampaignMapper.toDomain(saved)
    }

    override suspend fun findById(id: UUID): Campaign? =
        campaignR2dbcRepository.findById(id)?.let(CampaignMapper::toDomain)

    override suspend fun list(page: Int, size: Int): PagedResult<Campaign> {
        val offset = page.coerceAtLeast(0) * size.coerceAtLeast(1)
        val items = campaignR2dbcRepository.findPaged(size, offset)
            .map(CampaignMapper::toDomain)
            .toList()
        val total = campaignR2dbcRepository.countAll()
        return PagedResult(
            items = items,
            total = total,
            page = page,
            size = size
        )
    }

    override suspend fun listByPartner(
        partnerId: UUID,
        page: Int,
        size: Int,
        name: String?,
        status: CampaignStatus?
    ): PagedResult<Campaign> {
        val offset = page.coerceAtLeast(0) * size.coerceAtLeast(1)
        val items = campaignR2dbcRepository.findPagedByPartner(partnerId, status, name, size, offset)
            .map(CampaignMapper::toDomain)
            .toList()
        val total = campaignR2dbcRepository.countByPartner(partnerId, status, name)
        return PagedResult(
            items = items,
            total = total,
            page = page,
            size = size
        )
    }

    override suspend fun findAllActive(now: Instant): List<Campaign> =
        campaignR2dbcRepository.findAllActive(now)
            .map(CampaignMapper::toDomain)
            .toList()

    override suspend fun findActiveById(id: UUID, now: Instant): Campaign? =
        campaignR2dbcRepository.findActiveById(id, now)?.let(CampaignMapper::toDomain)

    override fun findStartingBefore(now: Instant): Flow<Campaign> =
        campaignR2dbcRepository.findStartingBefore(now).map(CampaignMapper::toDomain)

    override fun findEndingBefore(now: Instant): Flow<Campaign> =
        campaignR2dbcRepository.findEndingBefore(now).map(CampaignMapper::toDomain)
}
