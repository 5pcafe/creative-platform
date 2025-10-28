package com.vn.fivep.creativeplatform.membership.infrastructure.persistence.repository

import com.vn.fivep.creativeplatform.membership.domain.model.Wallet
import com.vn.fivep.creativeplatform.membership.domain.repository.WalletRepository
import com.vn.fivep.creativeplatform.membership.infrastructure.persistence.mapper.WalletMapper
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

@Repository
class WalletRepositoryImpl(
    private val walletR2dbcRepository: WalletR2dbcRepository
) : WalletRepository {

    @Transactional
    override suspend fun save(wallet: Wallet): Wallet {
        val saved = walletR2dbcRepository.save(
            WalletMapper.toEntity(wallet)
                .also { entity -> entity.updatedAt = Instant.now() }
        )
        return WalletMapper.toDomain(saved)
    }

    override suspend fun findById(id: UUID): Wallet? =
        walletR2dbcRepository.findById(id)?.let(WalletMapper::toDomain)

    override suspend fun findByUserId(userId: String): Wallet? =
        walletR2dbcRepository.findByUserId(userId)?.let(WalletMapper::toDomain)
}
