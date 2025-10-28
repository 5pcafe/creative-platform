package com.vn.fivep.creativeplatform.membership.infrastructure.persistence.repository

import com.vn.fivep.creativeplatform.membership.domain.model.WalletTransaction
import com.vn.fivep.creativeplatform.membership.domain.repository.WalletTransactionRepository
import com.vn.fivep.creativeplatform.membership.infrastructure.persistence.mapper.WalletTransactionMapper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

@Repository
class WalletTransactionRepositoryImpl(
    private val walletTransactionR2dbcRepository: WalletTransactionR2dbcRepository
) : WalletTransactionRepository {

    @Transactional
    override suspend fun save(transaction: WalletTransaction): WalletTransaction {
        val saved = walletTransactionR2dbcRepository.save(
            WalletTransactionMapper.toEntity(transaction)
                .also { entity -> entity.updatedAt = Instant.now() }
        )
        return WalletTransactionMapper.toDomain(saved)
    }

    override fun findByWalletId(walletId: UUID): Flow<WalletTransaction> =
        walletTransactionR2dbcRepository.findByWalletId(walletId)
            .map(WalletTransactionMapper::toDomain)

    override suspend fun findByCorrelationId(walletId: UUID, correlationId: UUID): WalletTransaction? =
        walletTransactionR2dbcRepository.findByWalletIdAndCorrelationId(walletId, correlationId)
            ?.let(WalletTransactionMapper::toDomain)
}
