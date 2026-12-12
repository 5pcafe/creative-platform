package com.vn.fivep.creativeplatform.rewards.infrastructure.persistence.mapper

import com.vn.fivep.creativeplatform.shared.infra.persistence.persistenceJsonMapper
import tools.jackson.module.kotlin.readValue
import com.vn.fivep.creativeplatform.rewards.domain.model.GiftCondition
import com.vn.fivep.creativeplatform.rewards.domain.model.GiftKind
import com.vn.fivep.creativeplatform.rewards.domain.model.GiftType
import com.vn.fivep.creativeplatform.rewards.infrastructure.persistence.entity.GiftTypeEntity

object GiftTypeMapper {
    private val mapper = persistenceJsonMapper()

    fun toEntity(domain: GiftType): GiftTypeEntity =
        GiftTypeEntity(
            id = domain.id,
            name = domain.name,
            description = domain.description,
            code = domain.code,
            imageUrl = domain.image,
            kind = domain.kind.name,
            conditionJson = mapper.writeValueAsString(domain.condition),
            discountMaxAmount = domain.discountMaxAmount,
            discountPercent = domain.discountPercent,
            minBillAmount = domain.minBillAmount,
            userGuide = domain.userGuide,
            createdAt = domain.createdAt,
            updatedAt = domain.updatedAt
        )

    fun toDomain(entity: GiftTypeEntity): GiftType {
        val condition = if (entity.conditionJson.isBlank()) {
            GiftCondition()
        } else {
            mapper.readValue<GiftCondition>(entity.conditionJson)
        }

        return GiftType(
            id = entity.id,
            name = entity.name,
            description = entity.description,
            code = entity.code,
            image = entity.imageUrl,
            kind = GiftKind.valueOf(entity.kind),
            condition = condition,
            discountMaxAmount = entity.discountMaxAmount,
            discountPercent = entity.discountPercent,
            minBillAmount = entity.minBillAmount,
            userGuide = entity.userGuide,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }
}
