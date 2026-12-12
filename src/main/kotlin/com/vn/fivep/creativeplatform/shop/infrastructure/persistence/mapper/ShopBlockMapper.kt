package com.vn.fivep.creativeplatform.shop.infrastructure.persistence.mapper

import tools.jackson.core.type.TypeReference
import com.vn.fivep.creativeplatform.shared.infra.persistence.persistenceJsonMapper
import com.vn.fivep.creativeplatform.shop.domain.model.BlockCondition
import com.vn.fivep.creativeplatform.shop.domain.model.BlockFilterCondition
import com.vn.fivep.creativeplatform.shop.domain.model.BlockStatus
import com.vn.fivep.creativeplatform.shop.domain.model.ShopBlock
import com.vn.fivep.creativeplatform.shop.infrastructure.persistence.entity.ShopBlockEntity
import java.util.UUID

object ShopBlockMapper {
    private val mapper = persistenceJsonMapper()
    private val uuidListType = object : TypeReference<List<UUID>>() {}
    private val stringListType = object : TypeReference<List<String>>() {}
    private val uuidListEmptyJson = "[]"

    fun toEntity(domain: ShopBlock): ShopBlockEntity =
        ShopBlockEntity(
            id = domain.id,
            title = domain.title,
            description = domain.description,
            priority = domain.priority,
            status = domain.status.name,
            filterCondition = domain.filterCondition.name,
            campaignIdsJson = mapper.writeValueAsString(domain.condition.campaignIds),
            serviceIdsJson = mapper.writeValueAsString(domain.condition.serviceIds),
            partnerId = domain.condition.partnerId,
            storeIdsJson = mapper.writeValueAsString(domain.condition.storeIds),
            startAt = domain.startAt,
            endAt = domain.endAt,
            createdAt = domain.createdAt,
            updatedAt = domain.updatedAt
        )

    fun toDomain(entity: ShopBlockEntity): ShopBlock =
        ShopBlock(
            id = entity.id,
            title = entity.title,
            description = entity.description,
            priority = entity.priority,
            status = BlockStatus.valueOf(entity.status),
            filterCondition = BlockFilterCondition.valueOf(entity.filterCondition),
            condition = BlockCondition(
                campaignIds = mapper.readValue(entity.campaignIdsJson.takeIf { it.isNotBlank() } ?: uuidListEmptyJson, uuidListType),
                serviceIds = mapper.readValue(entity.serviceIdsJson.takeIf { it.isNotBlank() } ?: "[]", stringListType),
                partnerId = entity.partnerId,
                storeIds = mapper.readValue(entity.storeIdsJson.takeIf { it.isNotBlank() } ?: uuidListEmptyJson, uuidListType)
            ),
            startAt = entity.startAt,
            endAt = entity.endAt,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
}
