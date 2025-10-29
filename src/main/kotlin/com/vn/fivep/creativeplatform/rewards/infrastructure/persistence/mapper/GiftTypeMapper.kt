package com.vn.fivep.creativeplatform.rewards.infrastructure.persistence.mapper

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import com.vn.fivep.creativeplatform.rewards.domain.model.GiftCondition
import com.vn.fivep.creativeplatform.rewards.domain.model.GiftKind
import com.vn.fivep.creativeplatform.rewards.domain.model.GiftType
import com.vn.fivep.creativeplatform.rewards.infrastructure.persistence.entity.GiftTypeEntity

object GiftTypeMapper {
    private val mapper = jacksonObjectMapper()

    fun toEntity(domain: GiftType): GiftTypeEntity =
        GiftTypeEntity(
            id = domain.id,
            name = domain.name,
            description = domain.description,
            code = domain.code,
            refName = domain.condition.refName,
            imageUrl = domain.image,
            kind = domain.kind.name,
            conditionJson = mapper.writeValueAsString(domain.condition),
            createdAt = domain.createdAt,
            updatedAt = domain.updatedAt
        )

    fun toDomain(entity: GiftTypeEntity): GiftType {
        val condition = if (entity.conditionJson.isBlank()) {
            GiftCondition(emptyList())
        } else {
            mapper.readValue<GiftCondition>(entity.conditionJson)
        }
        val enrichedCondition =
            if (condition.refName == null && entity.refName != null) condition.copy(refName = entity.refName) else condition

        return GiftType(
            id = entity.id,
            name = entity.name,
            description = entity.description,
            code = entity.code,
            image = entity.imageUrl,
            kind = GiftKind.valueOf(entity.kind),
            condition = enrichedCondition,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }
}
