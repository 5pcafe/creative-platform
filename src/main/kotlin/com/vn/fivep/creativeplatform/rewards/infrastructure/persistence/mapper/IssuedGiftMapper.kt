package com.vn.fivep.creativeplatform.rewards.infrastructure.persistence.mapper

import com.vn.fivep.creativeplatform.shared.infra.persistence.persistenceJsonMapper
import tools.jackson.module.kotlin.readValue
import com.vn.fivep.creativeplatform.rewards.domain.model.GiftCondition
import com.vn.fivep.creativeplatform.rewards.domain.model.IssuedGift
import com.vn.fivep.creativeplatform.rewards.domain.model.IssuedGiftState
import com.vn.fivep.creativeplatform.rewards.infrastructure.persistence.entity.IssuedGiftEntity

object IssuedGiftMapper {
    private val mapper = persistenceJsonMapper()

    fun toEntity(domain: IssuedGift): IssuedGiftEntity =
        IssuedGiftEntity(
            id = domain.id,
            userId = domain.userId,
            campaignId = domain.campaignId,
            giftTypeId = domain.giftTypeId,
            code = domain.code,
            giftName = domain.giftName,
            giftDescription = domain.giftDescription,
            giftRefId = domain.giftRefId,
            giftRefName = domain.giftRefName,
            imageUrl = domain.imageUrl,
            state = domain.state.name,
            issuedAt = domain.issuedAt,
            activatedAt = domain.activatedAt,
            redeemedAt = domain.redeemedAt,
            expiresAt = domain.expiresAt,
            partnerId = domain.partnerId,
            storeId = domain.storeId,
            staffId = domain.staffId,
            billId = domain.billId,
            billAmount = domain.billAmount,
            conditionJson = domain.conditionSnapshot?.let { mapper.writeValueAsString(it) },
            createdAt = domain.createdAt,
            updatedAt = domain.updatedAt
        )

    fun toDomain(entity: IssuedGiftEntity): IssuedGift =
        IssuedGift(
            id = entity.id,
            userId = entity.userId,
            campaignId = entity.campaignId,
            giftTypeId = entity.giftTypeId,
            code = entity.code,
            giftName = entity.giftName,
            giftDescription = entity.giftDescription,
            giftRefId = entity.giftRefId,
            giftRefName = entity.giftRefName,
            imageUrl = entity.imageUrl,
            state = IssuedGiftState.valueOf(entity.state),
            issuedAt = entity.issuedAt,
            activatedAt = entity.activatedAt,
            redeemedAt = entity.redeemedAt,
            expiresAt = entity.expiresAt,
            partnerId = entity.partnerId,
            storeId = entity.storeId,
            staffId = entity.staffId,
            billId = entity.billId,
            billAmount = entity.billAmount,
            conditionSnapshot = entity.conditionJson?.takeIf { it.isNotBlank() }?.let { mapper.readValue<GiftCondition>(it) },
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
}
