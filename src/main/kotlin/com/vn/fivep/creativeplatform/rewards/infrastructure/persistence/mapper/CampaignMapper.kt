package com.vn.fivep.creativeplatform.rewards.infrastructure.persistence.mapper

import com.vn.fivep.creativeplatform.rewards.domain.model.Campaign
import com.vn.fivep.creativeplatform.rewards.domain.model.CampaignSource
import com.vn.fivep.creativeplatform.rewards.domain.model.CampaignStatus
import com.vn.fivep.creativeplatform.rewards.infrastructure.persistence.entity.CampaignEntity

object CampaignMapper {
    fun toEntity(domain: Campaign): CampaignEntity =
        CampaignEntity(
            id = domain.id,
            giftTypeId = domain.giftTypeId,
            name = domain.name,
            source = domain.source.name,
            startAt = domain.startAt,
            endAt = domain.endAt,
            perUserLimit = domain.perUserLimit,
            status = domain.status.name,
            totalStock = domain.totalStock,
            price = domain.price,
            totalClaimed = domain.totalClaimed,
            createdAt = domain.createdAt,
            updatedAt = domain.updatedAt
        )

    fun toDomain(entity: CampaignEntity): Campaign =
        Campaign(
            id = entity.id,
            giftTypeId = entity.giftTypeId,
            name = entity.name,
            source = CampaignSource.valueOf(entity.source),
            startAt = entity.startAt,
            endAt = entity.endAt,
            perUserLimit = entity.perUserLimit,
            status = CampaignStatus.valueOf(entity.status),
            totalStock = entity.totalStock,
            price = entity.price,
            totalClaimed = entity.totalClaimed,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
}
