package com.vn.fivep.creativeplatform.rewards.infrastructure.persistence.repository

import com.vn.fivep.creativeplatform.rewards.domain.model.GiftType
import com.vn.fivep.creativeplatform.rewards.domain.repository.GiftTypeRepository
import com.vn.fivep.creativeplatform.rewards.infrastructure.persistence.mapper.GiftTypeMapper
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

@Repository
class GiftTypeRepositoryImpl(
    private val giftTypeR2dbcRepository: GiftTypeR2dbcRepository
) : GiftTypeRepository {

    @Transactional
    override suspend fun save(giftType: GiftType): GiftType {
        val saved = giftTypeR2dbcRepository.save(
            GiftTypeMapper.toEntity(giftType)
                .also { entity -> entity.updatedAt = Instant.now() }
        )
        return GiftTypeMapper.toDomain(saved)
    }

    override suspend fun findById(id: UUID): GiftType? =
        giftTypeR2dbcRepository.findById(id)?.let(GiftTypeMapper::toDomain)

    override suspend fun findByCode(code: String): GiftType? =
        giftTypeR2dbcRepository.findByCode(code)?.let(GiftTypeMapper::toDomain)

    override suspend fun list(page: Int, size: Int): PagedResult<GiftType> {
        val offset = page.coerceAtLeast(0) * size.coerceAtLeast(1)
        val items = giftTypeR2dbcRepository.findPaged(size, offset)
            .map(GiftTypeMapper::toDomain)
            .toList()
        val total = giftTypeR2dbcRepository.countAll()
        return PagedResult(
            items = items,
            total = total,
            page = page,
            size = size
        )
    }

    override suspend fun findAllByIds(ids: Collection<UUID>): List<GiftType> {
        if (ids.isEmpty()) return emptyList()
        return giftTypeR2dbcRepository.findAllByIds(ids)
            .map(GiftTypeMapper::toDomain)
            .toList()
    }
}
