package com.vn.fivep.creativeplatform.backoffice.api.mapper

import com.vn.fivep.creativeplatform.backoffice.api.dto.BackofficeGiftConditionDto
import com.vn.fivep.creativeplatform.backoffice.api.dto.BackofficeGiftConditionPartnerDto
import com.vn.fivep.creativeplatform.backoffice.api.dto.CampaignRequest
import com.vn.fivep.creativeplatform.backoffice.api.dto.CampaignResponse
import com.vn.fivep.creativeplatform.backoffice.api.dto.GiftTypeRequest
import com.vn.fivep.creativeplatform.backoffice.api.dto.GiftTypeResponse
import com.vn.fivep.creativeplatform.rewards.application.service.CampaignCommand
import com.vn.fivep.creativeplatform.rewards.application.service.GiftTypeCommand
import com.vn.fivep.creativeplatform.rewards.domain.model.Campaign
import com.vn.fivep.creativeplatform.rewards.domain.model.GiftCondition
import com.vn.fivep.creativeplatform.rewards.domain.model.GiftConditionPartnerScope
import com.vn.fivep.creativeplatform.rewards.domain.model.GiftType

fun BackofficeGiftConditionDto.toDomain(): GiftCondition =
    GiftCondition(
        serviceIds = serviceIds,
        partners = partners.map { it.toDomain() },
        refId = refId,
        refName = refName,
        note = note
    )

fun GiftCondition.toDto(): BackofficeGiftConditionDto =
    BackofficeGiftConditionDto(
        serviceIds = serviceIds,
        partners = partners.map { it.toDto() },
        refId = refId,
        refName = refName,
        note = note
    )

private fun BackofficeGiftConditionPartnerDto.toDomain(): GiftConditionPartnerScope =
    GiftConditionPartnerScope(
        partnerId = partnerId,
        storeIds = storeIds
    )

private fun GiftConditionPartnerScope.toDto(): BackofficeGiftConditionPartnerDto =
    BackofficeGiftConditionPartnerDto(
        partnerId = partnerId,
        storeIds = storeIds
    )

fun GiftTypeRequest.toCommand(): GiftTypeCommand =
    GiftTypeCommand(
        name = name,
        description = description,
        code = code,
        kind = kind,
        image = image,
        condition = condition.toDomain(),
        discountMaxAmount = discountMaxAmount,
        discountPercent = discountPercent,
        minBillAmount = minBillAmount,
        userGuide = userGuide
    )

fun GiftType.toResponse(): GiftTypeResponse =
    GiftTypeResponse(
        id = id ?: error("Gift type missing id"),
        name = name,
        description = description,
        code = code,
        kind = kind,
        image = image,
        condition = condition.toDto(),
        discountMaxAmount = discountMaxAmount,
        discountPercent = discountPercent,
        minBillAmount = minBillAmount,
        userGuide = userGuide,
        updatedAt = updatedAt
    )

fun CampaignRequest.toCommand(): CampaignCommand =
    CampaignCommand(
        giftTypeId = giftTypeId,
        name = name,
        source = source,
        partnerId = partnerId,
        startAt = startAt,
        endAt = endAt,
        perUserLimit = perUserLimit,
        status = status,
        totalStock = totalStock,
        price = price,
        giftExpiryType = giftExpiryType,
        giftExpiryValue = giftExpiryValue
    )

fun Campaign.toResponse(): CampaignResponse =
    CampaignResponse(
        id = id ?: error("Campaign missing id"),
        giftTypeId = giftTypeId,
        name = name,
        source = source,
        partnerId = partnerId,
        startAt = startAt,
        endAt = endAt,
        perUserLimit = perUserLimit,
        status = status,
        totalStock = totalStock,
        price = price,
        giftExpiryType = giftExpiryType,
        giftExpiryValue = giftExpiryValue,
        totalClaimed = totalClaimed,
        updatedAt = updatedAt
    )
