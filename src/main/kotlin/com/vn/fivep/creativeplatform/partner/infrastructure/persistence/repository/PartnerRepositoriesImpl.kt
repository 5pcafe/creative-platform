package com.vn.fivep.creativeplatform.partner.infrastructure.persistence.repository

import com.vn.fivep.creativeplatform.partner.domain.model.BudgetAllocation
import com.vn.fivep.creativeplatform.partner.domain.model.Partner
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerBillReceipt
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerBillState
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerCampaignDraftState
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerCampaignSync
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerCampaignSyncStatus
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerIssueState
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerBudget
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerBudgetRequest
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerBudgetRequestState
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerBudgetTransaction
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerCampaignDraft
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerCapability
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerIssueRequest
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerPointPolicy
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerPointTransaction
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerPointTransactionState
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerStaff
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerStore
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerBillReceiptRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerCampaignDraftRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerCampaignSyncRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerCapabilityRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerBudgetRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerBudgetRequestRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerBudgetTransactionRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerDailyAmount
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerIssueRequestRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerPointPolicyRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerPointTransactionRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.BudgetAllocationRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerSearchCriteria
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerStaffRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerStoreRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerStoreSearchCriteria
import com.vn.fivep.creativeplatform.partner.infrastructure.persistence.mapper.PartnerPersistenceMapper
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import org.springframework.stereotype.Repository
import java.time.Instant
import java.time.ZoneId
import java.util.UUID

@Repository
class PartnerRepositoryImpl(
    private val partnerR2dbcRepository: PartnerR2dbcRepository
) : PartnerRepository {
    override suspend fun save(partner: Partner): Partner {
        val entity = PartnerPersistenceMapper.toEntity(partner)
        val saved = partnerR2dbcRepository.save(entity)
        return PartnerPersistenceMapper.toDomain(saved)
    }

    override suspend fun findById(id: UUID): Partner? =
        partnerR2dbcRepository.findById(id)?.let(PartnerPersistenceMapper::toDomain)

    override suspend fun search(criteria: PartnerSearchCriteria): PagedResult<Partner> {
        val size = criteria.size.coerceAtLeast(1)
        val offset = criteria.page.coerceAtLeast(0) * size
        val items = partnerR2dbcRepository.search(criteria.name, criteria.status?.name, size, offset)
            .map(PartnerPersistenceMapper::toDomain)
            .toList()
        val total = partnerR2dbcRepository.countSearch(criteria.name, criteria.status?.name)
        return PagedResult(items, total, criteria.page, size)
    }
}

@Repository
class PartnerStoreRepositoryImpl(
    private val partnerStoreR2dbcRepository: PartnerStoreR2dbcRepository
) : PartnerStoreRepository {
    override suspend fun save(store: PartnerStore): PartnerStore {
        val entity = PartnerPersistenceMapper.toEntity(store)
        val saved = partnerStoreR2dbcRepository.save(entity)
        return PartnerPersistenceMapper.toDomain(saved)
    }

    override suspend fun findById(id: UUID): PartnerStore? =
        partnerStoreR2dbcRepository.findById(id)?.let(PartnerPersistenceMapper::toDomain)

    override suspend fun findByPartnerId(partnerId: UUID): List<PartnerStore> =
        partnerStoreR2dbcRepository.findByPartnerId(partnerId).map(PartnerPersistenceMapper::toDomain)

    override suspend fun search(criteria: PartnerStoreSearchCriteria): PagedResult<PartnerStore> {
        val size = criteria.size.coerceAtLeast(1)
        val offset = criteria.page.coerceAtLeast(0) * size
        val items = partnerStoreR2dbcRepository.search(criteria.partnerId, criteria.status?.name, size, offset)
            .map(PartnerPersistenceMapper::toDomain)
            .toList()
        val total = partnerStoreR2dbcRepository.countSearch(criteria.partnerId, criteria.status?.name)
        return PagedResult(items, total, criteria.page, size)
    }

    override suspend fun countByPartnerId(partnerId: UUID): Long =
        partnerStoreR2dbcRepository.countByPartnerId(partnerId)
}

@Repository
class PartnerStaffRepositoryImpl(
    private val partnerStaffR2dbcRepository: PartnerStaffR2dbcRepository
) : PartnerStaffRepository {
    override suspend fun save(staff: PartnerStaff): PartnerStaff {
        val entity = PartnerPersistenceMapper.toEntity(staff)
        val saved = partnerStaffR2dbcRepository.save(entity)
        return PartnerPersistenceMapper.toDomain(saved)
    }

    override suspend fun findById(id: UUID): PartnerStaff? =
        partnerStaffR2dbcRepository.findById(id)?.let(PartnerPersistenceMapper::toDomain)

    override suspend fun findByPartnerId(partnerId: UUID): List<PartnerStaff> =
        partnerStaffR2dbcRepository.findByPartnerId(partnerId).map(PartnerPersistenceMapper::toDomain)

    override suspend fun findByUsername(username: String): PartnerStaff? =
        partnerStaffR2dbcRepository.findByUsername(username)?.let(PartnerPersistenceMapper::toDomain)

    override suspend fun findByEmail(email: String): PartnerStaff? =
        partnerStaffR2dbcRepository.findByEmail(email)?.let(PartnerPersistenceMapper::toDomain)

    override suspend fun findByPhone(phone: String): PartnerStaff? =
        partnerStaffR2dbcRepository.findByPhone(phone)?.let(PartnerPersistenceMapper::toDomain)
}

@Repository
class PartnerCapabilityRepositoryImpl(
    private val partnerCapabilityR2dbcRepository: PartnerCapabilityR2dbcRepository
) : PartnerCapabilityRepository {
    override suspend fun save(capability: PartnerCapability): PartnerCapability {
        val saved = partnerCapabilityR2dbcRepository.save(PartnerPersistenceMapper.toEntity(capability))
        return PartnerPersistenceMapper.toDomain(saved)
    }

    override suspend fun findForPartner(partnerId: UUID): List<PartnerCapability> =
        partnerCapabilityR2dbcRepository.findForPartner(partnerId).map(PartnerPersistenceMapper::toDomain)

    override suspend fun findForStore(partnerId: UUID, storeId: UUID): List<PartnerCapability> =
        partnerCapabilityR2dbcRepository.findForStore(partnerId, storeId).map(PartnerPersistenceMapper::toDomain)
}

@Repository
class PartnerPointPolicyRepositoryImpl(
    private val partnerPointPolicyR2dbcRepository: PartnerPointPolicyR2dbcRepository
) : PartnerPointPolicyRepository {
    override suspend fun save(policy: PartnerPointPolicy): PartnerPointPolicy {
        val saved = partnerPointPolicyR2dbcRepository.save(PartnerPersistenceMapper.toEntity(policy))
        return PartnerPersistenceMapper.toDomain(saved)
    }

    override suspend fun findActivePolicy(partnerId: UUID, storeId: UUID?): PartnerPointPolicy? =
        partnerPointPolicyR2dbcRepository.findActivePolicy(partnerId, storeId)?.let(PartnerPersistenceMapper::toDomain)

    override suspend fun findByPartner(partnerId: UUID): List<PartnerPointPolicy> =
        partnerPointPolicyR2dbcRepository.findByPartner(partnerId).map(PartnerPersistenceMapper::toDomain)
}

@Repository
class PartnerPointTransactionRepositoryImpl(
    private val partnerPointTransactionR2dbcRepository: PartnerPointTransactionR2dbcRepository
) : PartnerPointTransactionRepository {
    override suspend fun save(transaction: PartnerPointTransaction): PartnerPointTransaction {
        val saved = partnerPointTransactionR2dbcRepository.save(PartnerPersistenceMapper.toEntity(transaction))
        return PartnerPersistenceMapper.toDomain(saved)
    }

    override suspend fun findById(id: UUID): PartnerPointTransaction? =
        partnerPointTransactionR2dbcRepository.findById(id)?.let(PartnerPersistenceMapper::toDomain)

    override fun findPendingBefore(timestamp: Instant) =
        partnerPointTransactionR2dbcRepository.findPendingBefore(timestamp)
            .map(PartnerPersistenceMapper::toDomain)

    override suspend fun search(
        partnerId: UUID?,
        storeId: UUID?,
        state: PartnerPointTransactionState?,
        page: Int,
        size: Int
    ): PagedResult<PartnerPointTransaction> {
        val limit = size.coerceAtLeast(1)
        val offset = page.coerceAtLeast(0) * limit
        val items = partnerPointTransactionR2dbcRepository.search(partnerId, storeId, state?.name, limit, offset)
            .map(PartnerPersistenceMapper::toDomain)
            .toList()
        val total = partnerPointTransactionR2dbcRepository.countSearch(partnerId, storeId, state?.name)
        return PagedResult(items, total, page, limit)
    }

    override suspend fun countCompletedByPartner(partnerId: UUID): Long =
        partnerPointTransactionR2dbcRepository.countCompletedByPartner(partnerId)

    override suspend fun sumCompletedPointsByPartner(partnerId: UUID): Long =
        partnerPointTransactionR2dbcRepository.sumCompletedPointsByPartner(partnerId)

    override suspend fun sumDailyAmountByPartner(
        partnerId: UUID,
        startInclusive: Instant,
        endExclusive: Instant,
        zoneId: ZoneId
    ): List<PartnerDailyAmount> =
        partnerPointTransactionR2dbcRepository
            .sumDailyAmountByPartner(partnerId, startInclusive, endExclusive, zoneId.id)
            .map { PartnerDailyAmount(it.day, it.totalAmount) }
            .toList()
}

@Repository
class PartnerBillReceiptRepositoryImpl(
    private val partnerBillReceiptR2dbcRepository: PartnerBillReceiptR2dbcRepository
) : PartnerBillReceiptRepository {
    override suspend fun save(bill: PartnerBillReceipt): PartnerBillReceipt {
        val saved = partnerBillReceiptR2dbcRepository.save(PartnerPersistenceMapper.toEntity(bill))
        return PartnerPersistenceMapper.toDomain(saved)
    }

    override suspend fun findById(id: UUID): PartnerBillReceipt? =
        partnerBillReceiptR2dbcRepository.findById(id)?.let(PartnerPersistenceMapper::toDomain)

    override suspend fun findByBillNumber(partnerId: UUID, storeId: UUID, billNumber: String): PartnerBillReceipt? =
        partnerBillReceiptR2dbcRepository.findByBillNumber(partnerId, storeId, billNumber)
            ?.let(PartnerPersistenceMapper::toDomain)

    override suspend fun listByState(state: PartnerBillState) =
        partnerBillReceiptR2dbcRepository.findByState(state.name)
            .map(PartnerPersistenceMapper::toDomain)
}

@Repository
class PartnerCampaignDraftRepositoryImpl(
    private val partnerCampaignDraftR2dbcRepository: PartnerCampaignDraftR2dbcRepository
) : PartnerCampaignDraftRepository {
    override suspend fun save(draft: PartnerCampaignDraft): PartnerCampaignDraft {
        val saved = partnerCampaignDraftR2dbcRepository.save(PartnerPersistenceMapper.toEntity(draft))
        return PartnerPersistenceMapper.toDomain(saved)
    }

    override suspend fun findById(id: UUID): PartnerCampaignDraft? =
        partnerCampaignDraftR2dbcRepository.findById(id)?.let(PartnerPersistenceMapper::toDomain)

    override suspend fun search(
        partnerId: UUID?,
        state: PartnerCampaignDraftState?,
        page: Int,
        size: Int
    ): PagedResult<PartnerCampaignDraft> {
        val limit = size.coerceAtLeast(1)
        val offset = page.coerceAtLeast(0) * limit
        val items = partnerCampaignDraftR2dbcRepository.search(partnerId, state?.name, limit, offset)
            .map(PartnerPersistenceMapper::toDomain)
            .toList()
        val total = partnerCampaignDraftR2dbcRepository.countSearch(partnerId, state?.name)
        return PagedResult(items, total, page, limit)
    }
}

@Repository
class PartnerCampaignSyncRepositoryImpl(
    private val partnerCampaignSyncR2dbcRepository: PartnerCampaignSyncR2dbcRepository
) : PartnerCampaignSyncRepository {
    override suspend fun save(sync: PartnerCampaignSync): PartnerCampaignSync {
        val saved = partnerCampaignSyncR2dbcRepository.save(PartnerPersistenceMapper.toEntity(sync))
        return PartnerPersistenceMapper.toDomain(saved)
    }

    override suspend fun findByDraftId(draftId: UUID): PartnerCampaignSync? =
        partnerCampaignSyncR2dbcRepository.findByDraftId(draftId)?.let(PartnerPersistenceMapper::toDomain)

    override suspend fun findByCampaignId(campaignId: UUID): PartnerCampaignSync? =
        partnerCampaignSyncR2dbcRepository.findByCampaignId(campaignId)?.let(PartnerPersistenceMapper::toDomain)

    override fun findFailed() =
        partnerCampaignSyncR2dbcRepository.findFailed()
            .map(PartnerPersistenceMapper::toDomain)
}

@Repository
class PartnerIssueRequestRepositoryImpl(
    private val partnerIssueRequestR2dbcRepository: PartnerIssueRequestR2dbcRepository
) : PartnerIssueRequestRepository {
    override suspend fun save(request: PartnerIssueRequest): PartnerIssueRequest {
        val saved = partnerIssueRequestR2dbcRepository.save(PartnerPersistenceMapper.toEntity(request))
        return PartnerPersistenceMapper.toDomain(saved)
    }

    override suspend fun findById(id: UUID): PartnerIssueRequest? =
        partnerIssueRequestR2dbcRepository.findById(id)?.let(PartnerPersistenceMapper::toDomain)

    override suspend fun search(
        partnerId: UUID?,
        storeId: UUID?,
        state: PartnerIssueState?,
        page: Int,
        size: Int
    ): PagedResult<PartnerIssueRequest> {
        val limit = size.coerceAtLeast(1)
        val offset = page.coerceAtLeast(0) * limit
        val items = partnerIssueRequestR2dbcRepository.search(partnerId, storeId, state?.name, limit, offset)
            .map(PartnerPersistenceMapper::toDomain)
            .toList()
        val total = partnerIssueRequestR2dbcRepository.countSearch(partnerId, storeId, state?.name)
        return PagedResult(items, total, page, limit)
    }
}

@Repository
class PartnerBudgetRepositoryImpl(
    private val partnerBudgetR2dbcRepository: PartnerBudgetR2dbcRepository
) : PartnerBudgetRepository {
    override suspend fun save(budget: PartnerBudget): PartnerBudget {
        val saved = partnerBudgetR2dbcRepository.save(PartnerPersistenceMapper.toEntity(budget))
        return PartnerPersistenceMapper.toDomain(saved)
    }

    override suspend fun findById(id: UUID): PartnerBudget? =
        partnerBudgetR2dbcRepository.findById(id)?.let(PartnerPersistenceMapper::toDomain)

    override suspend fun listByPartner(partnerId: UUID): List<PartnerBudget> =
        partnerBudgetR2dbcRepository.listByPartner(partnerId).map(PartnerPersistenceMapper::toDomain)
}

@Repository
class PartnerBudgetTransactionRepositoryImpl(
    private val partnerBudgetTransactionR2dbcRepository: PartnerBudgetTransactionR2dbcRepository
) : PartnerBudgetTransactionRepository {
    override suspend fun save(transaction: PartnerBudgetTransaction): PartnerBudgetTransaction {
        val saved = partnerBudgetTransactionR2dbcRepository.save(PartnerPersistenceMapper.toEntity(transaction))
        return PartnerPersistenceMapper.toDomain(saved)
    }

    override suspend fun findByAllocationId(allocationId: UUID): List<PartnerBudgetTransaction> =
        partnerBudgetTransactionR2dbcRepository.findByAllocationId(allocationId)
            .map(PartnerPersistenceMapper::toDomain)

    override suspend fun searchByBudget(
        budgetId: UUID,
        page: Int,
        size: Int
    ): PagedResult<PartnerBudgetTransaction> {
        val limit = size.coerceAtLeast(1)
        val offset = page.coerceAtLeast(0) * limit
        val items = partnerBudgetTransactionR2dbcRepository.searchByBudget(budgetId, limit, offset)
            .map(PartnerPersistenceMapper::toDomain)
            .toList()
        val total = partnerBudgetTransactionR2dbcRepository.countByBudget(budgetId)
        return PagedResult(items, total, page, limit)
    }
}

@Repository
class BudgetAllocationRepositoryImpl(
    private val budgetAllocationR2dbcRepository: BudgetAllocationR2dbcRepository
) : BudgetAllocationRepository {
    override suspend fun save(allocation: BudgetAllocation): BudgetAllocation {
        val saved = budgetAllocationR2dbcRepository.save(PartnerPersistenceMapper.toEntity(allocation))
        return PartnerPersistenceMapper.toDomain(saved)
    }

    override suspend fun findById(id: UUID): BudgetAllocation? =
        budgetAllocationR2dbcRepository.findById(id)?.let(PartnerPersistenceMapper::toDomain)

    override suspend fun findActiveByCampaign(campaignId: UUID): BudgetAllocation? =
        budgetAllocationR2dbcRepository.findActiveByCampaign(campaignId)?.let(PartnerPersistenceMapper::toDomain)

    override fun findActive(): Flow<BudgetAllocation> =
        budgetAllocationR2dbcRepository.findActive().map(PartnerPersistenceMapper::toDomain)

    override suspend fun search(
        budgetId: UUID?,
        partnerId: UUID?,
        page: Int,
        size: Int
    ): PagedResult<BudgetAllocation> {
        val limit = size.coerceAtLeast(1)
        val offset = page.coerceAtLeast(0) * limit
        val items = budgetAllocationR2dbcRepository.search(budgetId, partnerId, limit, offset)
            .map(PartnerPersistenceMapper::toDomain)
            .toList()
        val total = budgetAllocationR2dbcRepository.countSearch(budgetId, partnerId)
        return PagedResult(items, total, page, limit)
    }
}

@Repository
class PartnerBudgetRequestRepositoryImpl(
    private val partnerBudgetRequestR2dbcRepository: PartnerBudgetRequestR2dbcRepository
) : PartnerBudgetRequestRepository {
    override suspend fun save(request: PartnerBudgetRequest): PartnerBudgetRequest {
        val saved = partnerBudgetRequestR2dbcRepository.save(PartnerPersistenceMapper.toEntity(request))
        return PartnerPersistenceMapper.toDomain(saved)
    }

    override suspend fun findById(id: UUID): PartnerBudgetRequest? =
        partnerBudgetRequestR2dbcRepository.findById(id)?.let(PartnerPersistenceMapper::toDomain)

    override suspend fun search(
        partnerId: UUID?,
        state: PartnerBudgetRequestState?,
        page: Int,
        size: Int
    ): PagedResult<PartnerBudgetRequest> {
        val limit = size.coerceAtLeast(1)
        val offset = page.coerceAtLeast(0) * limit
        val items = partnerBudgetRequestR2dbcRepository.search(partnerId, state?.name, limit, offset)
            .map(PartnerPersistenceMapper::toDomain)
            .toList()
        val total = partnerBudgetRequestR2dbcRepository.countSearch(partnerId, state?.name)
        return PagedResult(items, total, page, limit)
    }
}
