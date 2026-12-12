package com.vn.fivep.creativeplatform.backoffice.api.rest.partner

import com.vn.fivep.creativeplatform.partner.api.dto.ApproveBudgetRequestDto
import com.vn.fivep.creativeplatform.partner.api.dto.BudgetAllocationResponse
import com.vn.fivep.creativeplatform.partner.api.dto.CreatePartnerBudgetRequest
import com.vn.fivep.creativeplatform.partner.api.dto.PartnerBudgetRequestResponse
import com.vn.fivep.creativeplatform.partner.api.dto.PartnerBudgetResponse
import com.vn.fivep.creativeplatform.partner.api.dto.PartnerBudgetTransactionResponse
import com.vn.fivep.creativeplatform.partner.api.dto.RejectBudgetRequestDto
import com.vn.fivep.creativeplatform.partner.api.dto.TopUpBudgetRequest
import com.vn.fivep.creativeplatform.partner.api.dto.toResponse
import com.vn.fivep.creativeplatform.partner.api.rest.mapItems
import com.vn.fivep.creativeplatform.partner.application.service.ApproveBudgetRequestCommand
import com.vn.fivep.creativeplatform.partner.application.service.CreatePartnerBudgetCommand
import com.vn.fivep.creativeplatform.partner.application.service.PartnerBudgetManagementService
import com.vn.fivep.creativeplatform.partner.application.service.RejectBudgetRequestCommand
import com.vn.fivep.creativeplatform.partner.application.service.TopUpPartnerBudgetCommand
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerBudgetRequestState
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import com.vn.fivep.creativeplatform.shared.application.security.PlatformSecurity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/backoffice/v1/partner-budgets")
class PartnerBudgetBackofficeController(
    private val partnerBudgetManagementService: PartnerBudgetManagementService
) {

    @GetMapping
    suspend fun listBudgets(
        @RequestParam partnerId: UUID
    ): List<PartnerBudgetResponse> =
        partnerBudgetManagementService.listBudgets(partnerId).map { it.toResponse() }

    @GetMapping("/{budgetId}/transactions")
    suspend fun listBudgetTransactions(
        @PathVariable budgetId: UUID,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): PagedResult<PartnerBudgetTransactionResponse> =
        partnerBudgetManagementService.listBudgetTransactions(budgetId, page, size)
            .mapItems { it.toResponse() }

    @GetMapping("/{budgetId}/allocations")
    suspend fun listBudgetAllocations(
        @PathVariable budgetId: UUID,
        @RequestParam(required = false) partnerId: UUID?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): PagedResult<BudgetAllocationResponse> =
        partnerBudgetManagementService.listBudgetAllocations(budgetId, partnerId, page, size)
            .mapItems { it.toResponse() }

    @PostMapping
    suspend fun createBudget(@RequestBody request: CreatePartnerBudgetRequest): PartnerBudgetResponse {
        val created = partnerBudgetManagementService.createBudget(
            CreatePartnerBudgetCommand(
                partnerId = request.partnerId,
                name = request.name,
                currency = request.currency,
                conversionRateToPlatformUnit = request.conversionRateToPlatformUnit,
                initialAmount = request.initialAmount,
                tags = request.tags
            )
        )
        return created.toResponse()
    }

    @PostMapping("/{budgetId}/top-up")
    suspend fun topUpBudget(
        @PathVariable budgetId: UUID,
        @RequestBody request: TopUpBudgetRequest
    ): PartnerBudgetResponse {
        val updated = partnerBudgetManagementService.topUpBudget(
            TopUpPartnerBudgetCommand(
                budgetId = budgetId,
                amount = request.amount,
                reason = request.reason
            )
        )
        return updated.toResponse()
    }

    @GetMapping("/requests")
    suspend fun listRequests(
        @RequestParam(required = false) partnerId: UUID?,
        @RequestParam(required = false) state: PartnerBudgetRequestState?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): PagedResult<PartnerBudgetRequestResponse> =
        partnerBudgetManagementService.listRequests(partnerId, state, page, size)
            .mapItems { it.toResponse() }

    @PostMapping("/requests/{requestId}/approve")
    suspend fun approveRequest(
        @PathVariable requestId: UUID,
        @RequestBody request: ApproveBudgetRequestDto
    ): PartnerBudgetRequestResponse {
        val approved = partnerBudgetManagementService.approveRequest(
            ApproveBudgetRequestCommand(
                requestId = requestId,
                reviewerId = currentReviewer(),
                budgetName = request.budgetName,
                conversionRateToPlatformUnit = request.conversionRateToPlatformUnit,
                tags = request.tags
            )
        )
        return approved.toResponse()
    }

    @PostMapping("/requests/{requestId}/reject")
    suspend fun rejectRequest(
        @PathVariable requestId: UUID,
        @RequestBody request: RejectBudgetRequestDto
    ): PartnerBudgetRequestResponse {
        val rejected = partnerBudgetManagementService.rejectRequest(
            RejectBudgetRequestCommand(
                requestId = requestId,
                reviewerId = currentReviewer(),
                reason = request.reason
            )
        )
        return rejected.toResponse()
    }

    private suspend fun currentReviewer(): UUID =
        UUID.fromString(PlatformSecurity.currentPrincipal().accountId)
}
