package com.vn.fivep.creativeplatform.membership.infrastructure.persistence.repository

import com.vn.fivep.creativeplatform.membership.infrastructure.persistence.entity.WalletEntity
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import java.util.UUID

interface WalletR2dbcRepository : CoroutineCrudRepository<WalletEntity, UUID> {
    suspend fun findByUserId(userId: String): WalletEntity?
}
