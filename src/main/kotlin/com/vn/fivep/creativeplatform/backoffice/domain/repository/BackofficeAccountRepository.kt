package com.vn.fivep.creativeplatform.backoffice.domain.repository

import com.vn.fivep.creativeplatform.backoffice.domain.model.BackofficeAccount
import java.util.UUID

interface BackofficeAccountRepository {
    suspend fun save(account: BackofficeAccount): BackofficeAccount
    suspend fun findById(id: UUID): BackofficeAccount?
    suspend fun findByUsername(username: String): BackofficeAccount?
    suspend fun findByEmail(email: String): BackofficeAccount?
    suspend fun findAll(): List<BackofficeAccount>
}
