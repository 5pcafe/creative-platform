package com.vn.fivep.creativeplatform.rewards.domain.repository

import com.vn.fivep.creativeplatform.rewards.domain.model.GiftType
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import java.util.UUID

interface GiftTypeRepository {
    suspend fun save(giftType: GiftType): GiftType
    suspend fun findById(id: UUID): GiftType?
    suspend fun findByCode(code: String): GiftType?
    suspend fun list(page: Int, size: Int): PagedResult<GiftType>
    suspend fun findAllByIds(ids: Collection<UUID>): List<GiftType>
}
