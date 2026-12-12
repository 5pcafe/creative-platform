package com.vn.fivep.creativeplatform.rewards.infrastructure.persistence.repository

import com.vn.fivep.creativeplatform.rewards.domain.model.IssuedGift
import com.vn.fivep.creativeplatform.rewards.domain.model.IssuedGiftState
import com.vn.fivep.creativeplatform.rewards.domain.repository.IssuedGiftRepository
import com.vn.fivep.creativeplatform.rewards.infrastructure.persistence.mapper.IssuedGiftMapper
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

@Repository
class IssuedGiftRepositoryImpl(
    private val issuedGiftR2dbcRepository: IssuedGiftR2dbcRepository
) : IssuedGiftRepository {

    @Transactional
    override suspend fun save(issuedGift: IssuedGift): IssuedGift {
        val saved = issuedGiftR2dbcRepository.save(
            IssuedGiftMapper.toEntity(issuedGift)
                .also { entity -> entity.updatedAt = Instant.now() }
        )
        return IssuedGiftMapper.toDomain(saved)
    }

    override suspend fun findById(id: UUID): IssuedGift? =
        issuedGiftR2dbcRepository.findById(id)?.let(IssuedGiftMapper::toDomain)

    override suspend fun findByCode(code: String): IssuedGift? =
        issuedGiftR2dbcRepository.findByCode(code)?.let(IssuedGiftMapper::toDomain)

    override fun findByUser(userId: String, state: IssuedGiftState?): Flow<IssuedGift> {
        val flow = if (state == null)
            issuedGiftR2dbcRepository.findByUser(userId)
        else
            issuedGiftR2dbcRepository.findByUserAndState(userId, state.name)
        return flow.map(IssuedGiftMapper::toDomain)
    }

    override suspend fun countIssued(userId: String, campaignId: UUID): Long =
        issuedGiftR2dbcRepository.countIssued(userId, campaignId)

    override suspend fun countAll(): Long =
        issuedGiftR2dbcRepository.countAll()

    override suspend fun countRedeemedByPartner(partnerId: UUID): Long =
        issuedGiftR2dbcRepository.countRedeemedByPartner(partnerId)

    override fun findExpiringBefore(now: Instant): Flow<IssuedGift> =
        issuedGiftR2dbcRepository.findExpiringBefore(now)
            .map(IssuedGiftMapper::toDomain)

    override suspend fun search(
        userId: String?,
        issuedGiftId: UUID?,
        code: String?,
        partnerId: UUID?,
        storeId: UUID?,
        page: Int,
        size: Int
    ): PagedResult<IssuedGift> {
        val limit = size.coerceAtLeast(1)
        val offset = page.coerceAtLeast(0) * limit
        val items = issuedGiftR2dbcRepository.search(userId, issuedGiftId, code, partnerId, storeId, limit, offset)
            .map(IssuedGiftMapper::toDomain)
            .toList()
        val total = issuedGiftR2dbcRepository.countSearch(userId, issuedGiftId, code, partnerId, storeId)
        return PagedResult(
            items = items,
            total = total,
            page = page,
            size = limit
        )
    }
}
