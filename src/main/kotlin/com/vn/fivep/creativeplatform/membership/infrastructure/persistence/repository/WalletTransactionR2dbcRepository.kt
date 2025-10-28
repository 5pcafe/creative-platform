package com.vn.fivep.creativeplatform.membership.infrastructure.persistence.repository

import com.vn.fivep.creativeplatform.membership.infrastructure.persistence.entity.WalletTransactionEntity
import kotlinx.coroutines.flow.Flow
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import java.util.UUID

interface WalletTransactionR2dbcRepository : CoroutineCrudRepository<WalletTransactionEntity, UUID> {
    fun findByWalletId(walletId: UUID): Flow<WalletTransactionEntity>
    suspend fun findByWalletIdAndCorrelationId(walletId: UUID, correlationId: UUID): WalletTransactionEntity?
}
