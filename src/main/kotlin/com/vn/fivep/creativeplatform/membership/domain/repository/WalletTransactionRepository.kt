package com.vn.fivep.creativeplatform.membership.domain.repository

import com.vn.fivep.creativeplatform.membership.domain.model.WalletTransaction
import kotlinx.coroutines.flow.Flow
import java.util.UUID

interface WalletTransactionRepository {
    suspend fun save(transaction: WalletTransaction): WalletTransaction
    fun findByWalletId(walletId: UUID): Flow<WalletTransaction>
    suspend fun findByCorrelationId(walletId: UUID, correlationId: UUID): WalletTransaction?
}
