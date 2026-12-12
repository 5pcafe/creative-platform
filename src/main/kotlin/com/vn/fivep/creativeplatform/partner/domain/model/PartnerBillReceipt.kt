package com.vn.fivep.creativeplatform.partner.domain.model

import java.time.Instant
import java.util.UUID

enum class PartnerBillState {
    PENDING,
    COMPLETED,
    REVERSED,
    FAILED
}

data class PartnerBillReceipt(
    val id: UUID? = null,
    val partnerId: UUID,
    val storeId: UUID,
    val staffId: UUID?,
    val userId: String,
    val billNumber: String,
    val billDate: Instant,
    val amount: Long,
    val state: PartnerBillState = PartnerBillState.PENDING,
    val pointTransactionId: UUID? = null,
    val createdAt: Instant? = null,
    val updatedAt: Instant? = null
) {
    fun markCompleted(transactionId: UUID): PartnerBillReceipt = copy(
        state = PartnerBillState.COMPLETED,
        pointTransactionId = transactionId
    )

    fun markFailed(): PartnerBillReceipt = copy(state = PartnerBillState.FAILED)

    fun markReversed(): PartnerBillReceipt = copy(state = PartnerBillState.REVERSED)
}
