package com.vn.fivep.creativeplatform.membership.infrastructure.persistence.mapper

import com.vn.fivep.creativeplatform.membership.domain.model.Wallet
import com.vn.fivep.creativeplatform.membership.infrastructure.persistence.entity.WalletEntity

object WalletMapper {

    fun toEntity(domain: Wallet): WalletEntity =
        WalletEntity(
            id = domain.id,
            userId = domain.userId,
            availablePoints = domain.availablePoints,
            redeemedPoints = domain.redeemedPoints,
            lifetimeAccrued = domain.lifetimeAccrued,
            createdAt = domain.createdAt,
            updatedAt = domain.updatedAt
        )

    fun toDomain(entity: WalletEntity): Wallet =
        Wallet(
            id = entity.id,
            userId = entity.userId,
            availablePoints = entity.availablePoints,
            redeemedPoints = entity.redeemedPoints,
            lifetimeAccrued = entity.lifetimeAccrued,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
}
