package com.vn.fivep.creativeplatform.rewards.infrastructure.persistence.repository

import com.vn.fivep.creativeplatform.rewards.domain.model.IssuedGift
import com.vn.fivep.creativeplatform.rewards.domain.model.IssuedGiftState
import com.vn.fivep.creativeplatform.rewards.domain.repository.IssuedGiftRepository
import com.vn.fivep.creativeplatform.rewards.infrastructure.persistence.mapper.IssuedGiftMapper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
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

    override fun findByUser(userId: String, state: IssuedGiftState?): Flow<IssuedGift> {
        val flow = if (state == null)
            issuedGiftR2dbcRepository.findByUser(userId)
        else
            issuedGiftR2dbcRepository.findByUserAndState(userId, state.name)
        return flow.map(IssuedGiftMapper::toDomain)
    }

    override suspend fun countIssued(userId: String, campaignId: UUID): Long =
        issuedGiftR2dbcRepository.countIssued(userId, campaignId)

    override fun findExpiringBefore(now: Instant): Flow<IssuedGift> =
        issuedGiftR2dbcRepository.findExpiringBefore(now)
            .map(IssuedGiftMapper::toDomain)
}
