package com.vn.fivep.creativeplatform.membership.infrastructure.persistence.mapper

import com.vn.fivep.creativeplatform.membership.domain.model.WalletTransaction
import com.vn.fivep.creativeplatform.membership.domain.model.WalletTransactionType
import com.vn.fivep.creativeplatform.membership.infrastructure.persistence.entity.WalletTransactionEntity

object WalletTransactionMapper {

    fun toEntity(domain: WalletTransaction): WalletTransactionEntity =
        WalletTransactionEntity(
            id = domain.id,
            walletId = domain.walletId,
            type = domain.type.name,
            points = domain.points,
            reason = domain.reason,
            correlationId = domain.correlationId,
            createdAt = domain.createdAt,
            updatedAt = domain.updatedAt
        )

    fun toDomain(entity: WalletTransactionEntity): WalletTransaction =
        WalletTransaction(
            id = entity.id,
            walletId = entity.walletId,
            type = WalletTransactionType.valueOf(entity.type),
            points = entity.points,
            reason = entity.reason,
            correlationId = entity.correlationId,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
}
