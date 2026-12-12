package com.vn.fivep.creativeplatform.partner.domain.model

import java.time.Instant
import java.util.UUID

enum class PartnerPointTransactionType {
    EARN,
    REFUND
}

enum class PartnerPointTransactionState {
    PENDING,
    COMPLETED,
    REVERSED,
    FAILED
}

data class PartnerPointTransaction(
    val id: UUID? = null,
    val partnerId: UUID,
    val storeId: UUID?,
    val staffId: UUID?,
    val billId: UUID?,
    val billNumber: String?,
    val userId: String,
    val points: Long,
    val amount: Long,
    val type: PartnerPointTransactionType,
    val state: PartnerPointTransactionState = PartnerPointTransactionState.PENDING,
    val walletOperationId: UUID? = null,
    val correlationId: UUID? = null,
    val createdAt: Instant? = null,
    val updatedAt: Instant? = null
) {
    fun markCompleted(operationId: UUID?): PartnerPointTransaction =
        copy(state = PartnerPointTransactionState.COMPLETED, walletOperationId = operationId)

    fun markFailed(): PartnerPointTransaction = copy(state = PartnerPointTransactionState.FAILED)

    fun markReversed(): PartnerPointTransaction = copy(state = PartnerPointTransactionState.REVERSED)
}
