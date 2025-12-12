package com.vn.fivep.creativeplatform.backoffice.api.dto

import com.vn.fivep.creativeplatform.backoffice.application.service.CreateBackofficeAccountCommand
import com.vn.fivep.creativeplatform.backoffice.application.service.UpdateBackofficeAccountCommand
import com.vn.fivep.creativeplatform.backoffice.domain.model.BackofficeAccount
import com.vn.fivep.creativeplatform.backoffice.domain.model.BackofficeAccountStatus
import com.vn.fivep.creativeplatform.backoffice.domain.model.BackofficeRole
import java.time.Instant
import java.util.UUID

data class CreateBackofficeAccountRequest(
    val fullName: String,
    val email: String,
    val password: String,
    val role: BackofficeRole
) {
    fun toCommand(): CreateBackofficeAccountCommand =
        CreateBackofficeAccountCommand(
            fullName = fullName,
            email = email,
            password = password,
            role = role
        )
}

data class UpdateBackofficeAccountRequest(
    val fullName: String,
    val email: String,
    val password: String?,
    val role: BackofficeRole,
    val status: BackofficeAccountStatus
) {
    fun toCommand(): UpdateBackofficeAccountCommand =
        UpdateBackofficeAccountCommand(
            fullName = fullName,
            email = email,
            password = password,
            role = role,
            status = status
        )
}

data class BackofficeAccountResponse(
    val id: UUID,
    val username: String,
    val fullName: String,
    val email: String,
    val role: BackofficeRole,
    val status: BackofficeAccountStatus,
    val createdAt: Instant?,
    val updatedAt: Instant?
)

fun BackofficeAccount.toResponse(): BackofficeAccountResponse =
    BackofficeAccountResponse(
        id = id ?: error("Backoffice account missing id"),
        username = username,
        fullName = fullName,
        email = email,
        role = role,
        status = status,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
