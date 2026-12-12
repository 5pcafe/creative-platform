package com.vn.fivep.creativeplatform.backoffice.api.mapper

import com.vn.fivep.creativeplatform.backoffice.api.dto.IssuedGiftBackofficeResponse
import com.vn.fivep.creativeplatform.backoffice.api.dto.RedeemIssuedGiftByCodeRequest
import com.vn.fivep.creativeplatform.backoffice.api.dto.RedemptionBackofficeResponse
import com.vn.fivep.creativeplatform.rewards.application.service.RedeemGiftByCodeCommand
import com.vn.fivep.creativeplatform.rewards.domain.model.IssuedGift
import com.vn.fivep.creativeplatform.rewards.domain.model.Redemption

fun IssuedGift.toBackofficeResponse(): IssuedGiftBackofficeResponse =
    IssuedGiftBackofficeResponse(
        id = id ?: error("Issued gift missing id"),
        userId = userId,
        campaignId = campaignId,
        giftTypeId = giftTypeId,
        code = code,
        giftName = giftName,
        giftDescription = giftDescription,
        giftRefId = giftRefId,
        giftRefName = giftRefName,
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
        condition = conditionSnapshot?.toDto(),
        createdAt = createdAt,
        updatedAt = updatedAt
    )

fun Redemption.toBackofficeResponse(): RedemptionBackofficeResponse =
    RedemptionBackofficeResponse(
        id = id ?: error("Redemption missing id"),
        issuedGiftId = issuedGiftId,
        storeId = storeId,
        partnerId = partnerId,
        staffId = staffId,
        amount = amount,
        createdAt = createdAt
    )

fun RedeemIssuedGiftByCodeRequest.toCommand(): RedeemGiftByCodeCommand =
    RedeemGiftByCodeCommand(
        code = code,
        storeId = storeId,
        amount = amount,
        partnerId = null,
        staffId = null
    )
