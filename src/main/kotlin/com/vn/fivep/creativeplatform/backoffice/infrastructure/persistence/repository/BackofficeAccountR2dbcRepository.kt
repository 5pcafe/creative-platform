package com.vn.fivep.creativeplatform.backoffice.infrastructure.persistence.repository

import com.vn.fivep.creativeplatform.backoffice.infrastructure.persistence.entity.BackofficeAccountEntity
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface BackofficeAccountR2dbcRepository : CoroutineCrudRepository<BackofficeAccountEntity, UUID> {
    suspend fun findByUsername(username: String): BackofficeAccountEntity?
    suspend fun findByEmail(email: String): BackofficeAccountEntity?
}
