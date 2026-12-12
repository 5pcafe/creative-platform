package com.vn.fivep.creativeplatform.backoffice.domain.model

import java.time.Instant
import java.util.UUID

enum class BackofficeRole {
    ADMIN,
    FINANCE,
    MARKETING
}

enum class BackofficeAccountStatus {
    ACTIVE,
    SUSPENDED
}

data class BackofficeAccount(
    val id: UUID? = null,
    val username: String,
    val fullName: String,
    val email: String,
    val passwordHash: String,
    val role: BackofficeRole,
    val status: BackofficeAccountStatus = BackofficeAccountStatus.ACTIVE,
    val createdAt: Instant? = null,
    val updatedAt: Instant? = null
)
