package com.vn.fivep.creativeplatform.rewards.infrastructure.persistence.repository

import com.vn.fivep.creativeplatform.rewards.domain.model.Redemption
import com.vn.fivep.creativeplatform.rewards.domain.repository.RedemptionRepository
import com.vn.fivep.creativeplatform.rewards.infrastructure.persistence.mapper.RedemptionMapper
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

@Repository
class RedemptionRepositoryImpl(
    private val redemptionR2dbcRepository: RedemptionR2dbcRepository
) : RedemptionRepository {

    @Transactional
    override suspend fun save(redemption: Redemption): Redemption {
        val saved = redemptionR2dbcRepository.save(
            RedemptionMapper.toEntity(redemption)
                .also { entity -> entity.updatedAt = Instant.now() }
        )
        return RedemptionMapper.toDomain(saved)
    }

    override suspend fun findByIssuedGift(issuedGiftId: UUID): Redemption? =
        redemptionR2dbcRepository.findByIssuedGiftId(issuedGiftId)?.let(RedemptionMapper::toDomain)
}
