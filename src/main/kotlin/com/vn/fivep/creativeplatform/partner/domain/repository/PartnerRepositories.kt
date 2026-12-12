package com.vn.fivep.creativeplatform.partner.domain.repository

import com.vn.fivep.creativeplatform.partner.domain.model.BudgetAllocation
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerBillReceipt
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerBillState
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerCampaignDraft
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerCampaignDraftState
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerCampaignSync
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerCapability
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerIssueRequest
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerIssueState
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerBudget
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerBudgetRequest
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerBudgetRequestState
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerBudgetTransaction
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerPointPolicy
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerPointTransaction
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerPointTransactionState
import com.vn.fivep.creativeplatform.partner.domain.model.Partner
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerStaff
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerStatus
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerStore
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerStoreStatus
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

data class PartnerSearchCriteria(
    val name: String? = null,
    val status: PartnerStatus? = null,
    val page: Int = 0,
    val size: Int = 20
)

interface PartnerRepository {
    suspend fun save(partner: Partner): Partner
    suspend fun findById(id: UUID): Partner?
    suspend fun search(criteria: PartnerSearchCriteria): PagedResult<Partner>
}

data class PartnerStoreSearchCriteria(
    val partnerId: UUID,
    val status: PartnerStoreStatus? = null,
    val page: Int = 0,
    val size: Int = 20
)

interface PartnerStoreRepository {
    suspend fun save(store: PartnerStore): PartnerStore
    suspend fun findById(id: UUID): PartnerStore?
    suspend fun findByPartnerId(partnerId: UUID): List<PartnerStore>
    suspend fun search(criteria: PartnerStoreSearchCriteria): PagedResult<PartnerStore>
    suspend fun countByPartnerId(partnerId: UUID): Long
}

interface PartnerStaffRepository {
    suspend fun save(staff: PartnerStaff): PartnerStaff
    suspend fun findById(id: UUID): PartnerStaff?
    suspend fun findByPartnerId(partnerId: UUID): List<PartnerStaff>
    suspend fun findByUsername(username: String): PartnerStaff?
    suspend fun findByEmail(email: String): PartnerStaff?
    suspend fun findByPhone(phone: String): PartnerStaff?
}

interface PartnerCapabilityRepository {
    suspend fun save(capability: PartnerCapability): PartnerCapability
    suspend fun findForPartner(partnerId: UUID): List<PartnerCapability>
    suspend fun findForStore(partnerId: UUID, storeId: UUID): List<PartnerCapability>
}

interface PartnerPointPolicyRepository {
    suspend fun save(policy: PartnerPointPolicy): PartnerPointPolicy
    suspend fun findActivePolicy(partnerId: UUID, storeId: UUID?): PartnerPointPolicy?
    suspend fun findByPartner(partnerId: UUID): List<PartnerPointPolicy>
}

interface PartnerPointTransactionRepository {
    suspend fun save(transaction: PartnerPointTransaction): PartnerPointTransaction
    suspend fun findById(id: UUID): PartnerPointTransaction?
    fun findPendingBefore(timestamp: Instant): Flow<PartnerPointTransaction>
    suspend fun search(
        partnerId: UUID?,
        storeId: UUID?,
        state: PartnerPointTransactionState?,
        page: Int,
        size: Int
    ): PagedResult<PartnerPointTransaction>
    suspend fun countCompletedByPartner(partnerId: UUID): Long
    suspend fun sumCompletedPointsByPartner(partnerId: UUID): Long
    suspend fun sumDailyAmountByPartner(
        partnerId: UUID,
        startInclusive: Instant,
        endExclusive: Instant,
        zoneId: ZoneId
    ): List<PartnerDailyAmount>
}

data class PartnerDailyAmount(
    val date: LocalDate,
    val totalAmount: Long
)

interface PartnerBillReceiptRepository {
    suspend fun save(bill: PartnerBillReceipt): PartnerBillReceipt
    suspend fun findById(id: UUID): PartnerBillReceipt?
    suspend fun findByBillNumber(partnerId: UUID, storeId: UUID, billNumber: String): PartnerBillReceipt?
    suspend fun listByState(state: PartnerBillState): Flow<PartnerBillReceipt>
}

interface PartnerCampaignDraftRepository {
    suspend fun save(draft: PartnerCampaignDraft): PartnerCampaignDraft
    suspend fun findById(id: UUID): PartnerCampaignDraft?
    suspend fun search(
        partnerId: UUID?,
        state: PartnerCampaignDraftState?,
        page: Int,
        size: Int
    ): PagedResult<PartnerCampaignDraft>
}

interface PartnerCampaignSyncRepository {
    suspend fun save(sync: PartnerCampaignSync): PartnerCampaignSync
    suspend fun findByDraftId(draftId: UUID): PartnerCampaignSync?
    suspend fun findByCampaignId(campaignId: UUID): PartnerCampaignSync?
    fun findFailed(): Flow<PartnerCampaignSync>
}

interface PartnerBudgetRepository {
    suspend fun save(budget: PartnerBudget): PartnerBudget
    suspend fun findById(id: UUID): PartnerBudget?
    suspend fun listByPartner(partnerId: UUID): List<PartnerBudget>
}

interface PartnerBudgetTransactionRepository {
    suspend fun save(transaction: PartnerBudgetTransaction): PartnerBudgetTransaction
    suspend fun findByAllocationId(allocationId: UUID): List<PartnerBudgetTransaction>
    suspend fun searchByBudget(budgetId: UUID, page: Int, size: Int): PagedResult<PartnerBudgetTransaction>
}

interface BudgetAllocationRepository {
    suspend fun save(allocation: BudgetAllocation): BudgetAllocation
    suspend fun findById(id: UUID): BudgetAllocation?
    suspend fun findActiveByCampaign(campaignId: UUID): BudgetAllocation?
    fun findActive(): Flow<BudgetAllocation>
    suspend fun search(budgetId: UUID?, partnerId: UUID?, page: Int, size: Int): PagedResult<BudgetAllocation>
}

interface PartnerBudgetRequestRepository {
    suspend fun save(request: PartnerBudgetRequest): PartnerBudgetRequest
    suspend fun findById(id: UUID): PartnerBudgetRequest?
    suspend fun search(
        partnerId: UUID?,
        state: PartnerBudgetRequestState?,
        page: Int,
        size: Int
    ): PagedResult<PartnerBudgetRequest>
}

interface PartnerIssueRequestRepository {
    suspend fun save(request: PartnerIssueRequest): PartnerIssueRequest
    suspend fun findById(id: UUID): PartnerIssueRequest?
    suspend fun search(
        partnerId: UUID?,
        storeId: UUID?,
        state: PartnerIssueState?,
        page: Int,
        size: Int
    ): PagedResult<PartnerIssueRequest>
}
