package com.vn.fivep.creativeplatform.backoffice.infrastructure.persistence.mapper

import com.vn.fivep.creativeplatform.backoffice.domain.model.BackofficeAccount
import com.vn.fivep.creativeplatform.backoffice.domain.model.BackofficeAccountStatus
import com.vn.fivep.creativeplatform.backoffice.domain.model.BackofficeRole
import com.vn.fivep.creativeplatform.backoffice.infrastructure.persistence.entity.BackofficeAccountEntity

object BackofficePersistenceMapper {

    fun toEntity(account: BackofficeAccount): BackofficeAccountEntity =
        BackofficeAccountEntity(
            id = account.id,
            username = account.username,
            fullName = account.fullName,
            email = account.email,
            passwordHash = account.passwordHash,
            role = account.role.name,
            status = account.status.name,
            createdAt = account.createdAt,
            updatedAt = account.updatedAt
        )

    fun toDomain(entity: BackofficeAccountEntity): BackofficeAccount =
        BackofficeAccount(
            id = entity.id,
            username = entity.username,
            fullName = entity.fullName,
            email = entity.email,
            passwordHash = entity.passwordHash,
            role = BackofficeRole.valueOf(entity.role),
            status = BackofficeAccountStatus.valueOf(entity.status),
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
}
