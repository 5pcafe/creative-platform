package com.vn.fivep.creativeplatform.partner.application.service

import com.vn.fivep.creativeplatform.partner.domain.model.PartnerBudget
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerBudgetRequest
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerBudgetRequestState
import com.vn.fivep.creativeplatform.partner.domain.repository.BudgetAllocationRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerBudgetRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerBudgetRequestRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerBudgetTransactionRepository
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

@Service
class PartnerBudgetManagementService(
    private val partnerBudgetService: PartnerBudgetService,
    private val partnerBudgetRepository: PartnerBudgetRepository,
    private val partnerBudgetRequestRepository: PartnerBudgetRequestRepository,
    private val partnerBudgetTransactionRepository: PartnerBudgetTransactionRepository,
    private val budgetAllocationRepository: BudgetAllocationRepository
) {

    suspend fun listBudgets(partnerId: UUID): List<PartnerBudget> =
        partnerBudgetRepository.listByPartner(partnerId)

    suspend fun getBudget(id: UUID): PartnerBudget? =
        partnerBudgetRepository.findById(id)

    suspend fun listBudgetTransactions(
        budgetId: UUID,
        page: Int,
        size: Int
    ) = partnerBudgetTransactionRepository.searchByBudget(budgetId, page, size)

    suspend fun listBudgetAllocations(
        budgetId: UUID?,
        partnerId: UUID?,
        page: Int,
        size: Int
    ) = budgetAllocationRepository.search(budgetId, partnerId, page, size)

    @Transactional
    suspend fun createBudget(command: CreatePartnerBudgetCommand): PartnerBudget =
        partnerBudgetService.createBudget(command)

    @Transactional
    suspend fun topUpBudget(command: TopUpPartnerBudgetCommand): PartnerBudget =
        partnerBudgetService.topUpBudget(command)

    @Transactional
    suspend fun createRequest(command: CreateBudgetRequestCommand): PartnerBudgetRequest {
        require(command.requestedAmount > 0) { "Requested amount must be positive" }
        command.budgetId?.let { budgetId ->
            val budget = partnerBudgetRepository.findById(budgetId) ?: error("Budget not found")
            require(budget.partnerId == command.partnerId) { "Budget does not belong to partner" }
            require(budget.currency == command.currency) { "Budget currency mismatch" }
        }
        val request = PartnerBudgetRequest(
            partnerId = command.partnerId,
            budgetId = command.budgetId,
            budgetName = command.budgetName,
            requestedAmount = command.requestedAmount,
            currency = command.currency,
            purpose = command.purpose,
            state = PartnerBudgetRequestState.PENDING
        )
        return partnerBudgetRequestRepository.save(request)
    }

    suspend fun listRequests(
        partnerId: UUID?,
        state: PartnerBudgetRequestState?,
        page: Int,
        size: Int
    ): PagedResult<PartnerBudgetRequest> =
        partnerBudgetRequestRepository.search(partnerId, state, page, size)

    @Transactional
    suspend fun approveRequest(command: ApproveBudgetRequestCommand): PartnerBudgetRequest {
        var request = partnerBudgetRequestRepository.findById(command.requestId) ?: error("Request not found")
        require(request.state == PartnerBudgetRequestState.PENDING) { "Request already processed" }
        val processedAt = Instant.now()
        val requestRef = request.id ?: command.requestId
        var resolvedBudgetName = request.budgetName
        val budgetId = request.budgetId ?: run {
            val name = command.budgetName ?: request.budgetName ?: error("Budget name required")
            val conversion = command.conversionRateToPlatformUnit ?: error("Conversion rate required")
            val created = partnerBudgetService.createBudget(
                CreatePartnerBudgetCommand(
                    partnerId = request.partnerId,
                    name = name,
                    currency = request.currency,
                    conversionRateToPlatformUnit = conversion,
                    initialAmount = request.requestedAmount,
                    tags = command.tags,
                    budgetRequestId = requestRef
                )
            )
            resolvedBudgetName = name
            created.id ?: error("Budget missing id after creation")
        }

        if (request.budgetId != null) {
            val budget = partnerBudgetRepository.findById(budgetId) ?: error("Budget not found")
            require(budget.currency == request.currency) { "Budget currency mismatch" }
            if (resolvedBudgetName == null) {
                resolvedBudgetName = budget.name
            }
            partnerBudgetService.topUpBudget(
                TopUpPartnerBudgetCommand(
                    budgetId = budget.id ?: budgetId,
                    amount = request.requestedAmount,
                    budgetRequestId = requestRef,
                    reason = "REQUEST_APPROVAL"
                )
            )
        }

        request = request.copy(
            budgetId = budgetId,
            budgetName = resolvedBudgetName ?: request.budgetName,
            state = PartnerBudgetRequestState.APPROVED,
            reviewerId = command.reviewerId,
            reviewedAt = processedAt,
            rejectionReason = null
        )
        return partnerBudgetRequestRepository.save(request)
    }

    @Transactional
    suspend fun rejectRequest(command: RejectBudgetRequestCommand): PartnerBudgetRequest {
        val request = partnerBudgetRequestRepository.findById(command.requestId) ?: error("Request not found")
        require(request.state == PartnerBudgetRequestState.PENDING) { "Request already processed" }
        val rejected = request.copy(
            state = PartnerBudgetRequestState.REJECTED,
            reviewerId = command.reviewerId,
            reviewedAt = Instant.now(),
            rejectionReason = command.reason
        )
        return partnerBudgetRequestRepository.save(rejected)
    }
}
