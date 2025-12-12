package com.vn.fivep.creativeplatform.backoffice.infrastructure.persistence.repository

import com.vn.fivep.creativeplatform.backoffice.domain.model.BackofficeAccount
import com.vn.fivep.creativeplatform.backoffice.domain.repository.BackofficeAccountRepository
import com.vn.fivep.creativeplatform.backoffice.infrastructure.persistence.mapper.BackofficePersistenceMapper
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class BackofficeAccountRepositoryImpl(
    private val accountR2dbcRepository: BackofficeAccountR2dbcRepository
) : BackofficeAccountRepository {

    override suspend fun save(account: BackofficeAccount): BackofficeAccount {
        val saved = accountR2dbcRepository.save(BackofficePersistenceMapper.toEntity(account))
        return BackofficePersistenceMapper.toDomain(saved)
    }

    override suspend fun findById(id: UUID): BackofficeAccount? =
        accountR2dbcRepository.findById(id)?.let(BackofficePersistenceMapper::toDomain)

    override suspend fun findByUsername(username: String): BackofficeAccount? =
        accountR2dbcRepository.findByUsername(username)?.let(BackofficePersistenceMapper::toDomain)

    override suspend fun findByEmail(email: String): BackofficeAccount? =
        accountR2dbcRepository.findByEmail(email)?.let(BackofficePersistenceMapper::toDomain)

    override suspend fun findAll(): List<BackofficeAccount> =
        accountR2dbcRepository.findAll()
            .map(BackofficePersistenceMapper::toDomain)
            .toList()
}
