package com.vn.fivep.creativeplatform.partner.domain.model

import java.time.Instant
import java.util.UUID

enum class PartnerIssueType {
    POINTS,
    MANUAL
}

enum class PartnerIssueState {
    REQUESTED,
    ISSUED,
    REJECTED,
    FAILED
}

data class PartnerIssueRequest(
    val id: UUID? = null,
    val partnerId: UUID,
    val storeId: UUID?,
    val staffId: UUID?,
    val campaignId: UUID,
    val userId: String,
    val billId: UUID?,
    val billAmount: Long?,
    val type: PartnerIssueType,
    val state: PartnerIssueState = PartnerIssueState.REQUESTED,
    val issuedGiftId: UUID? = null,
    val createdAt: Instant? = null,
    val updatedAt: Instant? = null
) {
    fun markIssued(giftId: UUID): PartnerIssueRequest = copy(
        state = PartnerIssueState.ISSUED,
        issuedGiftId = giftId
    )

    fun reject(): PartnerIssueRequest = copy(state = PartnerIssueState.REJECTED)

    fun fail(): PartnerIssueRequest = copy(state = PartnerIssueState.FAILED)
}
