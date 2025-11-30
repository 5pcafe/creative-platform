package com.vn.fivep.creativeplatform.partner.domain.model

import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

enum class BudgetAllocationState {
    HELD,
    ACTIVE,
    RELEASED,
    CLOSED
}

enum class PartnerBudgetTransactionType {
    ALLOCATE,
    HOLD,
    RELEASE,
    CONSUME,
    REFUND,
    ADJUST
}

enum class PartnerBudgetRequestState {
    PENDING,
    APPROVED,
    REJECTED
}

data class PartnerBudget(
    val id: UUID? = null,
    val partnerId: UUID,
    val name: String,
    val currency: String = "VND",
    val conversionRateToPlatformUnit: BigDecimal = BigDecimal("0.001"),
    val totalAmount: Long,
    val reservedAmount: Long,
    val usedAmount: Long,
    val tags: Set<String> = emptySet(),
    val createdAt: Instant? = null,
    val updatedAt: Instant? = null
) {
    val availableAmount: Long
        get() = totalAmount - reservedAmount - usedAmount

    fun withTotals(total: Long, reserved: Long, used: Long): PartnerBudget =
        copy(totalAmount = total, reservedAmount = reserved, usedAmount = used)
}

data class PartnerBudgetTransaction(
    val id: UUID? = null,
    val partnerId: UUID,
    val budgetId: UUID,
    val allocationId: UUID? = null,
    val campaignId: UUID? = null,
    val budgetRequestId: UUID? = null,
    val reason: String? = null,
    val type: PartnerBudgetTransactionType,
    val amount: Long,
    val currency: String,
    val createdAt: Instant? = null,
    val updatedAt: Instant? = null
)

data class BudgetAllocation(
    val id: UUID? = null,
    val partnerId: UUID,
    val budgetId: UUID,
    val campaignDraftId: UUID,
    val campaignId: UUID? = null,
    val allocatedAmount: Long,
    val consumedAmount: Long,
    val budgetCurrency: String,
    val conversionRateToPlatformUnit: BigDecimal,
    val platformTotal: Long,
    val unitPrice: Long,
    val totalStock: Long,
    val state: BudgetAllocationState,
    val createdAt: Instant? = null,
    val updatedAt: Instant? = null
) {
    fun markActive(campaignId: UUID): BudgetAllocation = copy(
        campaignId = campaignId,
        state = BudgetAllocationState.ACTIVE
    )

    fun markReleased(): BudgetAllocation = copy(state = BudgetAllocationState.RELEASED)

    fun markClosed(consumed: Long): BudgetAllocation =
        copy(consumedAmount = consumed, state = BudgetAllocationState.CLOSED)
}

data class PartnerBudgetRequest(
    val id: UUID? = null,
    val partnerId: UUID,
    val budgetId: UUID? = null,
    val budgetName: String? = null,
    val requestedAmount: Long,
    val currency: String,
    val purpose: String?,
    val rejectionReason: String? = null,
    val state: PartnerBudgetRequestState,
    val reviewerId: UUID? = null,
    val reviewedAt: Instant? = null,
    val createdAt: Instant? = null,
    val updatedAt: Instant? = null
)
