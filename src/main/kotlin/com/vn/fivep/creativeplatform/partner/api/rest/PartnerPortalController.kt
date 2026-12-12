package com.vn.fivep.creativeplatform.partner.api.rest

import com.vn.fivep.creativeplatform.partner.api.dto.BillEarnRequest
import com.vn.fivep.creativeplatform.partner.api.dto.BudgetAllocationResponse
import com.vn.fivep.creativeplatform.partner.api.dto.CampaignDraftDetailResponse
import com.vn.fivep.creativeplatform.partner.api.dto.CampaignDraftRequest
import com.vn.fivep.creativeplatform.partner.api.dto.CampaignDraftResponse
import com.vn.fivep.creativeplatform.partner.api.dto.CreateBudgetRequestDto
import com.vn.fivep.creativeplatform.partner.api.dto.IssueGiftRequest
import com.vn.fivep.creativeplatform.partner.api.dto.PartnerBudgetRequestResponse
import com.vn.fivep.creativeplatform.partner.api.dto.PartnerBudgetResponse
import com.vn.fivep.creativeplatform.partner.api.dto.PartnerBudgetTransactionResponse
import com.vn.fivep.creativeplatform.partner.api.dto.PartnerCampaignDetailResponse
import com.vn.fivep.creativeplatform.partner.api.dto.PartnerCampaignResponse
import com.vn.fivep.creativeplatform.partner.api.dto.PartnerMetricsResponse
import com.vn.fivep.creativeplatform.partner.api.dto.PartnerPointTransactionResponse
import com.vn.fivep.creativeplatform.partner.api.dto.PartnerProfileResponse
import com.vn.fivep.creativeplatform.partner.api.dto.PartnerStaffRequest
import com.vn.fivep.creativeplatform.partner.api.dto.PartnerStaffResponse
import com.vn.fivep.creativeplatform.partner.api.dto.PartnerStaffUpdateRequest
import com.vn.fivep.creativeplatform.partner.api.dto.PartnerStoreRequest
import com.vn.fivep.creativeplatform.partner.api.dto.PartnerStoreResponse
import com.vn.fivep.creativeplatform.partner.api.dto.PartnerStoreStatusRequest
import com.vn.fivep.creativeplatform.partner.api.dto.PointPolicyRequest
import com.vn.fivep.creativeplatform.partner.api.dto.PointPolicyResponse
import com.vn.fivep.creativeplatform.partner.api.dto.toDetailResponse
import com.vn.fivep.creativeplatform.partner.api.dto.toDomainCampaign
import com.vn.fivep.creativeplatform.partner.api.dto.toDomainGift
import com.vn.fivep.creativeplatform.partner.api.dto.toResponse
import com.vn.fivep.creativeplatform.partner.api.dto.toPartnerCampaignDetailResponse
import com.vn.fivep.creativeplatform.partner.api.dto.toPartnerCampaignResponse
import com.vn.fivep.creativeplatform.partner.application.security.PartnerPermissionService
import com.vn.fivep.creativeplatform.partner.application.security.PartnerPrincipal
import com.vn.fivep.creativeplatform.partner.application.service.BillIngestionCommand
import com.vn.fivep.creativeplatform.partner.application.service.CampaignDraftCommand
import com.vn.fivep.creativeplatform.partner.application.service.CreateStaffCommand
import com.vn.fivep.creativeplatform.partner.application.service.CreateBudgetRequestCommand
import com.vn.fivep.creativeplatform.partner.application.service.IssueGiftCommand
import com.vn.fivep.creativeplatform.partner.application.service.PartnerBudgetManagementService
import com.vn.fivep.creativeplatform.partner.application.service.PartnerCampaignService
import com.vn.fivep.creativeplatform.partner.application.service.PartnerGiftIssueService
import com.vn.fivep.creativeplatform.partner.application.service.PartnerMetricsService
import com.vn.fivep.creativeplatform.partner.application.service.PartnerReportingService
import com.vn.fivep.creativeplatform.partner.application.service.PartnerPointPolicyService
import com.vn.fivep.creativeplatform.partner.application.service.PartnerPointsService
import com.vn.fivep.creativeplatform.partner.application.service.PartnerStaffService
import com.vn.fivep.creativeplatform.partner.application.service.PartnerStoreService
import com.vn.fivep.creativeplatform.partner.application.service.PointPolicyCommand
import com.vn.fivep.creativeplatform.partner.application.service.UpdateStaffCommand
import com.vn.fivep.creativeplatform.partner.application.service.UpsertStoreCommand
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerStaff
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerStore
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerPointTransactionState
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerBudget
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerBudgetRequestState
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerStoreSearchCriteria
import com.vn.fivep.creativeplatform.rewards.domain.model.CampaignStatus
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import com.vn.fivep.creativeplatform.shared.application.security.PlatformSecurity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/partner/v1")
class PartnerPortalController(
    private val partnerStoreService: PartnerStoreService,
    private val partnerStaffService: PartnerStaffService,
    private val partnerPointsService: PartnerPointsService,
    private val partnerCampaignService: PartnerCampaignService,
    private val partnerGiftIssueService: PartnerGiftIssueService,
    private val partnerMetricsService: PartnerMetricsService,
    private val partnerPointPolicyService: PartnerPointPolicyService,
    private val partnerReportingService: PartnerReportingService,
    private val partnerPermissionService: PartnerPermissionService,
    private val partnerBudgetManagementService: PartnerBudgetManagementService
) {

    @GetMapping("/profile")
    suspend fun profile(): PartnerProfileResponse {
        val principal = currentPrincipal()
        return PartnerProfileResponse(
            partnerId = principal.partnerId,
            staffId = principal.staffId,
            username = principal.username,
            role = principal.staffRole,
            storeIds = principal.storeIds
        )
    }

    @GetMapping("/metrics")
    suspend fun metrics(): PartnerMetricsResponse {
        val principal = currentPrincipal()
        return partnerMetricsService.getMetrics(principal.partnerId).toResponse()
    }

    @PostMapping("/stores")
    suspend fun createStore(@RequestBody request: PartnerStoreRequest): PartnerStoreResponse {
        val principal = currentPrincipal()
        val store = partnerStoreService.createStore(
            UpsertStoreCommand(
                partnerId = principal.partnerId,
                name = request.name,
                address = request.address,
                latitude = request.latitude,
                longitude = request.longitude,
                contactName = request.contactName,
                contactPhone = request.contactPhone,
                contactEmail = request.contactEmail,
                openingHours = request.openingHours,
                images = request.images
            ),
            principal
        )
        return store.toResponse()
    }

    @GetMapping("/stores")
    suspend fun listStores(): List<PartnerStoreResponse> {
        val principal = currentPrincipal()
        return partnerStoreService.search(
            PartnerStoreSearchCriteria(
                partnerId = principal.partnerId,
                size = 100
            )
        ).items.map { it.toResponse() }
    }

    @GetMapping("/stores/accessible")
    suspend fun listAccessibleStores(): List<PartnerStoreResponse> {
        val principal = currentPrincipal()
        return partnerStoreService.listAccessibleStores(principal).map { it.toResponse() }
    }

    @PutMapping("/stores/{storeId}")
    suspend fun updateStore(
        @PathVariable storeId: UUID,
        @RequestBody request: PartnerStoreRequest
    ): PartnerStoreResponse {
        val principal = currentPrincipal()
        val store = partnerStoreService.updateStore(
            storeId,
            UpsertStoreCommand(
                partnerId = principal.partnerId,
                name = request.name,
                address = request.address,
                latitude = request.latitude,
                longitude = request.longitude,
                contactName = request.contactName,
                contactPhone = request.contactPhone,
                contactEmail = request.contactEmail,
                openingHours = request.openingHours,
                images = request.images
            ),
            principal
        )
        return store.toResponse()
    }

    @PatchMapping("/stores/{storeId}/status")
    suspend fun changeStoreStatus(
        @PathVariable storeId: UUID,
        @RequestBody request: PartnerStoreStatusRequest
    ): PartnerStoreResponse {
        val principal = currentPrincipal()
        val store = partnerStoreService.changeStatus(storeId, request.status, principal)
        return store.toResponse()
    }

    @PostMapping("/staff")
    suspend fun createStaff(@RequestBody request: PartnerStaffRequest): PartnerStaffResponse {
        val principal = currentPrincipal()
        val staff = partnerStaffService.createStaff(
            CreateStaffCommand(
                partnerId = principal.partnerId,
                rawPassword = request.password,
                fullName = request.fullName,
                email = request.email,
                phone = request.phone,
                role = request.role,
                storeIds = request.storeIds,
                capabilities = emptySet()
            ),
            principal
        )
        return staff.toResponse()
    }

    @GetMapping("/staff")
    suspend fun listStaff(): List<PartnerStaffResponse> {
        val principal = currentPrincipal()
        return partnerStaffService.listByPartner(principal.partnerId).map {
            it.toResponse()
        }
    }

    @PutMapping("/staff/{staffId}")
    suspend fun updateStaff(
        @PathVariable staffId: UUID,
        @RequestBody request: PartnerStaffUpdateRequest
    ): PartnerStaffResponse {
        val principal = currentPrincipal()
        val staff = partnerStaffService.updateStaff(
            staffId,
            UpdateStaffCommand(
                fullName = request.fullName,
                email = request.email,
                phone = request.phone,
                role = request.role,
                storeIds = request.storeIds,
                capabilities = emptySet()
            ),
            principal
        )
        return staff.toResponse()
    }

    @PostMapping("/staff/{staffId}/suspend")
    suspend fun suspendStaff(@PathVariable staffId: UUID): PartnerStaffResponse {
        val principal = currentPrincipal()
        val staff = partnerStaffService.suspendStaff(staffId, principal)
        return staff.toResponse()
    }

    @PostMapping("/staff/{staffId}/activate")
    suspend fun activateStaff(@PathVariable staffId: UUID): PartnerStaffResponse {
        val principal = currentPrincipal()
        val staff = partnerStaffService.activateStaff(staffId, principal)
        return staff.toResponse()
    }

    @PostMapping("/policies")
    suspend fun createPolicy(@RequestBody request: PointPolicyRequest): PointPolicyResponse {
        val principal = currentPrincipal()
        val policy = partnerPointPolicyService.upsert(
            PointPolicyCommand(
                partnerId = principal.partnerId,
                storeId = request.storeId,
                minBillAmount = request.minBillAmount,
                stepAmount = request.stepAmount,
                pointPerStep = request.pointPerStep,
                multiplier = request.multiplier,
                maxPointsPerBill = request.maxPointsPerBill
            )
        )
        return PointPolicyResponse(
            policy.id,
            policy.storeId,
            policy.minBillAmount,
            policy.stepAmount,
            policy.pointPerStep,
            policy.multiplier,
            policy.maxPointsPerBill
        )
    }

    @GetMapping("/policies")
    suspend fun listPolicies(): List<PointPolicyResponse> {
        val principal = currentPrincipal()
        return partnerPointPolicyService.list(principal.partnerId).map {
            PointPolicyResponse(
                it.id,
                it.storeId,
                it.minBillAmount,
                it.stepAmount,
                it.pointPerStep,
                it.multiplier,
                it.maxPointsPerBill
            )
        }
    }

    @GetMapping("/point-transactions")
    suspend fun listPointTransactions(
        @RequestParam(required = false) storeId: UUID?,
        @RequestParam(required = false) state: PartnerPointTransactionState?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): PagedResult<PartnerPointTransactionResponse> {
        val principal = currentPrincipal()
        storeId?.let {
            require(partnerPermissionService.canManageStore(it, principal)) { "Not allowed" }
        }
        return partnerReportingService.searchPointTransactions(principal.partnerId, storeId, state, page, size)
            .mapItems { it.toResponse() }
    }

    @GetMapping("/budgets")
    suspend fun listBudgets(): List<PartnerBudgetResponse> {
        val principal = currentPrincipal()
        return partnerBudgetManagementService.listBudgets(principal.partnerId)
            .map { it.toResponse() }
    }

    @PostMapping("/budget-requests")
    suspend fun createBudgetRequest(@RequestBody request: CreateBudgetRequestDto): PartnerBudgetRequestResponse {
        val principal = currentPrincipal()
        val created = partnerBudgetManagementService.createRequest(
            CreateBudgetRequestCommand(
                partnerId = principal.partnerId,
                budgetId = request.budgetId,
                budgetName = request.budgetName,
                requestedAmount = request.requestedAmount,
                currency = request.currency,
                purpose = request.purpose
            )
        )
        return created.toResponse()
    }

    @GetMapping("/budget-requests")
    suspend fun listBudgetRequests(
        @RequestParam(required = false) state: PartnerBudgetRequestState?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): PagedResult<PartnerBudgetRequestResponse> {
        val principal = currentPrincipal()
        return partnerBudgetManagementService.listRequests(principal.partnerId, state, page, size)
            .mapItems { it.toResponse() }
    }

    @GetMapping("/budgets/{budgetId}/transactions")
    suspend fun listBudgetTransactions(
        @PathVariable budgetId: UUID,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): PagedResult<PartnerBudgetTransactionResponse> {
        val principal = currentPrincipal()
        val budget = ensureBudgetOwnership(budgetId, principal)
        return partnerBudgetManagementService.listBudgetTransactions(budget.id ?: budgetId, page, size)
            .mapItems { it.toResponse() }
    }

    @GetMapping("/budgets/{budgetId}/allocations")
    suspend fun listBudgetAllocations(
        @PathVariable budgetId: UUID,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): PagedResult<BudgetAllocationResponse> {
        val principal = currentPrincipal()
        ensureBudgetOwnership(budgetId, principal)
        return partnerBudgetManagementService
            .listBudgetAllocations(budgetId, principal.partnerId, page, size)
            .mapItems { it.toResponse() }
    }

    @PostMapping("/campaign-drafts")
    suspend fun createDraft(@RequestBody request: CampaignDraftRequest): CampaignDraftResponse {
        val principal = currentPrincipal()
        val draft = partnerCampaignService.createDraft(
            CampaignDraftCommand(
                partnerId = principal.partnerId,
                storeIds = request.storeIds,
                giftTemplate = request.gift.toDomainGift(),
                campaignTemplate = request.campaign.toDomainCampaign(),
                notes = request.notes,
                fundingMode = request.fundingMode,
                budgetId = request.budgetId,
                budgetAmount = request.budgetAmount
            ),
            principal
        )
        return draft.toResponse()
    }

    @GetMapping("/campaign-drafts/{draftId}")
    suspend fun getDraft(@PathVariable draftId: UUID): CampaignDraftDetailResponse {
        val principal = currentPrincipal()
        val draft = partnerCampaignService.getDraft(draftId, principal)
        return draft.toDetailResponse()
    }

    @GetMapping("/campaign-drafts")
    suspend fun listDrafts(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): PagedResult<CampaignDraftResponse> {
        val principal = currentPrincipal()
        return partnerCampaignService.listDrafts(principal.partnerId, page, size)
            .mapItems { it.toResponse() }
    }

    @PostMapping("/campaign-drafts/{draftId}/submit")
    suspend fun submitDraft(@PathVariable draftId: UUID): CampaignDraftResponse {
        val principal = currentPrincipal()
        val draft = partnerCampaignService.submitDraft(draftId, principal)
        return draft.toResponse()
    }

    @GetMapping("/campaigns")
    suspend fun listCampaigns(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int,
        @RequestParam(required = false) name: String?,
        @RequestParam(required = false) status: CampaignStatus?
    ): PagedResult<PartnerCampaignResponse> {
        val principal = currentPrincipal()
        return partnerCampaignService.listCampaigns(principal.partnerId, page, size, name, status)
            .mapItems { it.toPartnerCampaignResponse() }
    }

    @GetMapping("/campaigns/{campaignId}")
    suspend fun getCampaign(@PathVariable campaignId: UUID): PartnerCampaignDetailResponse {
        val principal = currentPrincipal()
        val campaign = partnerCampaignService.getCampaign(principal.partnerId, campaignId)
        return campaign.toPartnerCampaignDetailResponse()
    }

    @PostMapping("/bills")
    suspend fun ingestBill(@RequestBody request: BillEarnRequest) {
        val principal = currentPrincipal()
        require(partnerPermissionService.canGrantPoints(request.storeId, principal)) { "Not allowed" }
        partnerPointsService.processBill(
            BillIngestionCommand(
                partnerId = principal.partnerId,
                storeId = request.storeId,
                staffId = principal.staffId,
                billNumber = request.billNumber,
                billDate = request.billDate,
                amount = request.amount,
                userId = request.userId
            )
        )
    }

    @PostMapping("/campaigns/{campaignId}/issue")
    suspend fun issueGift(
        @PathVariable campaignId: UUID,
        @RequestBody request: IssueGiftRequest
    ) {
        val principal = currentPrincipal()
        request.storeId?.let {
            require(partnerPermissionService.canIssueGift(it, principal)) { "Not allowed" }
        }
        partnerGiftIssueService.issue(
            IssueGiftCommand(
                partnerId = principal.partnerId,
                storeId = request.storeId,
                staffId = principal.staffId,
                campaignId = campaignId,
                userId = request.userId,
                billId = request.billId,
                billAmount = request.billAmount,
                issueByPoints = request.issueByPoints
            )
        )
    }

    private suspend fun currentPrincipal(): PartnerPrincipal =
        PlatformSecurity.currentPrincipalAs<PartnerPrincipal>()

    private suspend fun ensureBudgetOwnership(
        budgetId: UUID,
        principal: PartnerPrincipal
    ): PartnerBudget = partnerBudgetManagementService.getBudget(budgetId)
        ?.also { require(it.partnerId == principal.partnerId) { "Not allowed" } }
        ?: error("Budget not found")

    private fun PartnerStore.toResponse(): PartnerStoreResponse = PartnerStoreResponse(
        id = id,
        name = name,
        status = status,
        address = address,
        latitude = latitude,
        longitude = longitude,
        contactName = contactName,
        contactPhone = contactPhone,
        contactEmail = contactEmail,
        openingHours = openingHours,
        images = images
    )

    private fun PartnerStaff.toResponse(): PartnerStaffResponse =
        PartnerStaffResponse(id, username, fullName, email, phone, role, storeIds)
}
