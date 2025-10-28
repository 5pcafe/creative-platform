package com.vn.fivep.creativeplatform.rewards.infrastructure.persistence.repository

import com.vn.fivep.creativeplatform.rewards.infrastructure.persistence.entity.RedemptionEntity
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import java.util.UUID

interface RedemptionR2dbcRepository : CoroutineCrudRepository<RedemptionEntity, UUID> {
    suspend fun findByIssuedGiftId(issuedGiftId: UUID): RedemptionEntity?
}
