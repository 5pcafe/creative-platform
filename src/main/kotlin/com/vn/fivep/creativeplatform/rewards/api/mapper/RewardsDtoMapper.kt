package com.vn.fivep.creativeplatform.rewards.api.mapper

import com.vn.fivep.creativeplatform.rewards.api.dto.GiftConditionDto
import com.vn.fivep.creativeplatform.rewards.api.dto.GiftConditionPartnerDto
import com.vn.fivep.creativeplatform.rewards.api.dto.IssueByPointsRequest
import com.vn.fivep.creativeplatform.rewards.api.dto.IssuedGiftResponse
import com.vn.fivep.creativeplatform.rewards.api.dto.RedeemGiftRequest
import com.vn.fivep.creativeplatform.rewards.api.dto.RedemptionResponse
import com.vn.fivep.creativeplatform.rewards.application.service.IssueByPointsCommand
import com.vn.fivep.creativeplatform.rewards.application.service.RedeemGiftCommand
import com.vn.fivep.creativeplatform.rewards.domain.model.GiftCondition
import com.vn.fivep.creativeplatform.rewards.domain.model.GiftConditionPartnerScope
import com.vn.fivep.creativeplatform.rewards.domain.model.IssuedGift
import com.vn.fivep.creativeplatform.rewards.domain.model.Redemption
import java.util.UUID

fun GiftConditionDto.toDomain(): GiftCondition =
    GiftCondition(
        serviceIds = serviceIds,
        partners = partners.map { it.toDomain() },
        refId = refId,
        refName = refName,
        note = note
    )

fun GiftCondition.toDto(): GiftConditionDto =
    GiftConditionDto(
        serviceIds = serviceIds,
        partners = partners.map { it.toDto() },
        refId = refId,
        refName = refName,
        note = note
    )

private fun GiftConditionPartnerDto.toDomain(): GiftConditionPartnerScope =
    GiftConditionPartnerScope(
        partnerId = partnerId,
        storeIds = storeIds
    )

private fun GiftConditionPartnerScope.toDto(): GiftConditionPartnerDto =
    GiftConditionPartnerDto(
        partnerId = partnerId,
        storeIds = storeIds
    )

fun IssueByPointsRequest.toCommand(campaignId: UUID): IssueByPointsCommand =
    IssueByPointsCommand(
        userId = userId,
        campaignId = campaignId,
        partnerId = partnerId,
        storeId = storeId,
        staffId = staffId,
        billId = billId,
        billAmount = billAmount
    )

fun IssuedGift.toResponse(): IssuedGiftResponse =
    IssuedGiftResponse(
        id = id ?: error("Issued gift missing id"),
        userId = userId,
        campaignId = campaignId,
        giftTypeId = giftTypeId,
        code = code,
        giftName = giftName,
        giftDescription = giftDescription,
        giftRefId = giftRefId,
        giftRefName = giftRefName,
        giftTypeImage = imageUrl,
        state = state,
        issuedAt = issuedAt,
        activatedAt = activatedAt,
        redeemedAt = redeemedAt,
        expiresAt = expiresAt,
        partnerId = partnerId,
        storeId = storeId,
        staffId = staffId,
        billId = billId,
        billAmount = billAmount,
        condition = conditionSnapshot?.toDto()
    )

fun RedeemGiftRequest.toCommand(issuedGiftId: UUID): RedeemGiftCommand =
    RedeemGiftCommand(
        issuedGiftId = issuedGiftId,
        storeId = storeId,
        amount = amount,
        partnerId = partnerId,
        staffId = staffId
    )

fun Redemption.toResponse(): RedemptionResponse =
    RedemptionResponse(
        id = id ?: error("Redemption missing id"),
        issuedGiftId = issuedGiftId,
        storeId = storeId,
        partnerId = partnerId,
        staffId = staffId,
        amount = amount,
        createdAt = createdAt
    )
