package com.vn.fivep.creativeplatform.rewards.infrastructure.persistence.mapper

import com.vn.fivep.creativeplatform.rewards.domain.model.Redemption
import com.vn.fivep.creativeplatform.rewards.infrastructure.persistence.entity.RedemptionEntity

object RedemptionMapper {

    fun toEntity(domain: Redemption): RedemptionEntity =
        RedemptionEntity(
            id = domain.id,
            issuedGiftId = domain.issuedGiftId,
            storeId = domain.storeId,
            amount = domain.amount,
            createdAt = domain.createdAt,
            updatedAt = domain.createdAt
        )

    fun toDomain(entity: RedemptionEntity): Redemption =
        Redemption(
            id = entity.id,
            issuedGiftId = entity.issuedGiftId,
            storeId = entity.storeId,
            amount = entity.amount,
            createdAt = entity.createdAt
        )
}
