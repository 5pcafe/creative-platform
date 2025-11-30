package com.vn.fivep.creativeplatform.partner.application.service

import com.vn.fivep.creativeplatform.partner.domain.model.BudgetAllocation
import com.vn.fivep.creativeplatform.partner.domain.model.BudgetAllocationState
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerBudget
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerBudgetTransaction
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerBudgetTransactionType
import com.vn.fivep.creativeplatform.partner.domain.repository.BudgetAllocationRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerBudgetRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerBudgetTransactionRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant
import java.util.UUID

data class BudgetHoldCommand(
    val partnerId: UUID,
    val budgetId: UUID,
    val campaignDraftId: UUID,
    val amount: Long,
    val totalStock: Long
)

@Service
class PartnerBudgetService(
    private val partnerBudgetRepository: PartnerBudgetRepository,
    private val budgetAllocationRepository: BudgetAllocationRepository,
    private val partnerBudgetTransactionRepository: PartnerBudgetTransactionRepository
) {

    @Transactional
    suspend fun createBudget(command: CreatePartnerBudgetCommand): PartnerBudget {
        require(command.initialAmount >= 0) { "Initial amount cannot be negative" }
        val budget = PartnerBudget(
            partnerId = command.partnerId,
            name = command.name,
            currency = command.currency,
            conversionRateToPlatformUnit = command.conversionRateToPlatformUnit,
            totalAmount = command.initialAmount,
            reservedAmount = 0,
            usedAmount = 0,
            tags = command.tags
        )
        val saved = partnerBudgetRepository.save(budget)
        if (command.initialAmount > 0) {
            appendBudgetTransaction(
                budgetId = saved.id ?: error("Budget missing id"),
                partnerId = saved.partnerId,
                currency = saved.currency,
                type = PartnerBudgetTransactionType.ALLOCATE,
                amount = command.initialAmount,
                budgetRequestId = command.budgetRequestId,
                reason = "INITIAL_ALLOCATION"
            )
        }
        return saved
    }

    @Transactional
    suspend fun topUpBudget(command: TopUpPartnerBudgetCommand): PartnerBudget {
        require(command.amount > 0) { "Top up amount must be positive" }
        val budget = partnerBudgetRepository.findById(command.budgetId) ?: error("Budget not found")
        val updated = updateBudgetAmounts(budget, deltaTotal = command.amount)
        appendBudgetTransaction(
            budgetId = updated.id ?: error("Budget missing id"),
            partnerId = updated.partnerId,
            currency = updated.currency,
            type = PartnerBudgetTransactionType.ALLOCATE,
            amount = command.amount,
            budgetRequestId = command.budgetRequestId,
            reason = command.reason
        )
        return updated
    }

    @Transactional
    suspend fun holdForDraft(command: BudgetHoldCommand): BudgetAllocation {
        require(command.amount > 0) { "Budget amount must be positive" }
        require(command.totalStock > 0) { "totalStock must be positive" }
        val budget = partnerBudgetRepository.findById(command.budgetId) ?: error("Budget not found")
        require(budget.partnerId == command.partnerId) { "Budget does not belong to partner" }
        require(budget.availableAmount >= command.amount) { "Insufficient available budget" }

        val platformTotal = budget.conversionRateToPlatformUnit
            .multiply(BigDecimal.valueOf(command.amount))
            .setScale(0, RoundingMode.DOWN)
            .longValueExact()
        require(platformTotal > 0) { "Calculated platform total must be positive" }
        val unitPrice = BigDecimal.valueOf(platformTotal)
            .divide(BigDecimal.valueOf(command.totalStock), 0, RoundingMode.DOWN)
            .longValueExact()
        require(unitPrice > 0) { "Calculated unit price must be positive" }

        val allocation = BudgetAllocation(
            partnerId = command.partnerId,
            budgetId = command.budgetId,
            campaignDraftId = command.campaignDraftId,
            allocatedAmount = command.amount,
            consumedAmount = 0,
            budgetCurrency = budget.currency,
            conversionRateToPlatformUnit = budget.conversionRateToPlatformUnit,
            platformTotal = platformTotal,
            unitPrice = unitPrice,
            totalStock = command.totalStock,
            state = BudgetAllocationState.HELD
        )
        val savedAllocation = budgetAllocationRepository.save(allocation)
        updateBudgetAmounts(budget, deltaReserved = command.amount)
        appendAllocationTransaction(
            allocation = savedAllocation,
            type = PartnerBudgetTransactionType.HOLD,
            amount = command.amount,
            reason = "HOLD_FOR_DRAFT:${command.campaignDraftId}"
        )
        return savedAllocation
    }

    @Transactional
    suspend fun activateAllocation(allocationId: UUID, campaignId: UUID): BudgetAllocation {
        var allocation = budgetAllocationRepository.findById(allocationId) ?: error("Allocation not found")
        if (allocation.state == BudgetAllocationState.ACTIVE && allocation.campaignId == campaignId) {
            return allocation
        }
        require(allocation.state == BudgetAllocationState.HELD) { "Allocation not in HELD state" }
        allocation = allocation.copy(
            state = BudgetAllocationState.ACTIVE,
            campaignId = campaignId
        )
        return budgetAllocationRepository.save(allocation)
    }

    @Transactional
    suspend fun releaseAllocation(allocationId: UUID): BudgetAllocation {
        var allocation = budgetAllocationRepository.findById(allocationId) ?: error("Allocation not found")
        if (allocation.state == BudgetAllocationState.RELEASED) return allocation
        val budget = partnerBudgetRepository.findById(allocation.budgetId) ?: error("Budget not found")
        val releaseAmount = allocation.allocatedAmount - allocation.consumedAmount
        if (releaseAmount > 0) {
            updateBudgetAmounts(budget, deltaReserved = -releaseAmount)
            appendAllocationTransaction(
                allocation = allocation,
                type = PartnerBudgetTransactionType.RELEASE,
                amount = releaseAmount,
                reason = "DRAFT_RELEASE"
            )
        }
        allocation = allocation.markReleased()
        return budgetAllocationRepository.save(allocation)
    }

    @Transactional
    suspend fun closeAllocation(allocationId: UUID, consumedAmount: Long): BudgetAllocation {
        require(consumedAmount >= 0) { "consumedAmount must be non-negative" }
        var allocation = budgetAllocationRepository.findById(allocationId) ?: error("Allocation not found")
        if (allocation.state == BudgetAllocationState.CLOSED) return allocation
        require(
            allocation.state == BudgetAllocationState.ACTIVE ||
                allocation.state == BudgetAllocationState.HELD
        ) { "Allocation already closed" }
        val budget = partnerBudgetRepository.findById(allocation.budgetId) ?: error("Budget not found")
        val consumed = consumedAmount.coerceAtMost(allocation.allocatedAmount)
        val unused = allocation.allocatedAmount - consumed
        updateBudgetAmounts(budget, deltaReserved = -allocation.allocatedAmount, deltaUsed = consumed)
        if (consumed > 0) {
            appendAllocationTransaction(
                allocation = allocation,
                type = PartnerBudgetTransactionType.CONSUME,
                amount = consumed,
                reason = "CAMPAIGN_CONSUME"
            )
        }
        if (unused > 0) {
            appendAllocationTransaction(
                allocation = allocation,
                type = PartnerBudgetTransactionType.RELEASE,
                amount = unused,
                reason = "CAMPAIGN_RELEASE"
            )
        }
        allocation = allocation.markClosed(consumed)
        return budgetAllocationRepository.save(allocation)
    }

    private suspend fun updateBudgetAmounts(
        budget: PartnerBudget,
        deltaTotal: Long = 0,
        deltaReserved: Long = 0,
        deltaUsed: Long = 0
    ): PartnerBudget {
        val updated = budget.copy(
            totalAmount = budget.totalAmount + deltaTotal,
            reservedAmount = budget.reservedAmount + deltaReserved,
            usedAmount = budget.usedAmount + deltaUsed
        )
        require(updated.totalAmount >= 0) { "Total amount cannot be negative" }
        require(updated.reservedAmount >= 0) { "Reserved amount cannot be negative" }
        require(updated.usedAmount >= 0) { "Used amount cannot be negative" }
        require(updated.availableAmount >= 0) { "Budget exceeds total funds" }
        return partnerBudgetRepository.save(updated)
    }

    private suspend fun appendAllocationTransaction(
        allocation: BudgetAllocation,
        type: PartnerBudgetTransactionType,
        amount: Long,
        reason: String? = null
    ) {
        appendBudgetTransaction(
            budgetId = allocation.budgetId,
            partnerId = allocation.partnerId,
            currency = allocation.budgetCurrency,
            type = type,
            amount = amount,
            allocationId = allocation.id,
            campaignId = allocation.campaignId,
            reason = reason
        )
    }

    private suspend fun appendBudgetTransaction(
        budgetId: UUID,
        partnerId: UUID,
        currency: String,
        type: PartnerBudgetTransactionType,
        amount: Long,
        budgetRequestId: UUID? = null,
        reason: String? = null,
        allocationId: UUID? = null,
        campaignId: UUID? = null
    ) {
        if (amount <= 0) return
        val tx = PartnerBudgetTransaction(
            partnerId = partnerId,
            budgetId = budgetId,
            allocationId = allocationId,
            campaignId = campaignId,
            budgetRequestId = budgetRequestId,
            reason = reason,
            type = type,
            amount = amount,
            currency = currency,
            createdAt = Instant.now()
        )
        partnerBudgetTransactionRepository.save(tx)
    }
}
