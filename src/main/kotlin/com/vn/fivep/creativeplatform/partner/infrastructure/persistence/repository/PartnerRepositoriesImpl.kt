package com.vn.fivep.creativeplatform.partner.infrastructure.persistence.repository

import com.vn.fivep.creativeplatform.partner.domain.model.PartnerBillState
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerCampaignDraftState
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerCampaignSync
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerCampaignSyncStatus
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerIssueState
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerPointTransactionState
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerBillReceiptRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerCampaignDraftRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerCampaignSyncRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerCapabilityRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerDailyAmount
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerIssueRequestRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerPointPolicyRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerPointTransactionRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerSearchCriteria
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerStaffRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerStoreRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerStoreSearchCriteria
import com.vn.fivep.creativeplatform.partner.infrastructure.persistence.mapper.PartnerPersistenceMapper
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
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
    override suspend fun save(partner: com.vn.fivep.creativeplatform.partner.domain.model.Partner): com.vn.fivep.creativeplatform.partner.domain.model.Partner {
        val entity = PartnerPersistenceMapper.toEntity(partner)
        val saved = partnerR2dbcRepository.save(entity)
        return PartnerPersistenceMapper.toDomain(saved)
    }

    override suspend fun findById(id: UUID): com.vn.fivep.creativeplatform.partner.domain.model.Partner? =
        partnerR2dbcRepository.findById(id)?.let(PartnerPersistenceMapper::toDomain)

    override suspend fun search(criteria: PartnerSearchCriteria): PagedResult<com.vn.fivep.creativeplatform.partner.domain.model.Partner> {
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
    override suspend fun save(store: com.vn.fivep.creativeplatform.partner.domain.model.PartnerStore): com.vn.fivep.creativeplatform.partner.domain.model.PartnerStore {
        val entity = PartnerPersistenceMapper.toEntity(store)
        val saved = partnerStoreR2dbcRepository.save(entity)
        return PartnerPersistenceMapper.toDomain(saved)
    }

    override suspend fun findById(id: UUID): com.vn.fivep.creativeplatform.partner.domain.model.PartnerStore? =
        partnerStoreR2dbcRepository.findById(id)?.let(PartnerPersistenceMapper::toDomain)

    override suspend fun findByPartnerId(partnerId: UUID): List<com.vn.fivep.creativeplatform.partner.domain.model.PartnerStore> =
        partnerStoreR2dbcRepository.findByPartnerId(partnerId).map(PartnerPersistenceMapper::toDomain)

    override suspend fun search(criteria: PartnerStoreSearchCriteria): PagedResult<com.vn.fivep.creativeplatform.partner.domain.model.PartnerStore> {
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
    override suspend fun save(staff: com.vn.fivep.creativeplatform.partner.domain.model.PartnerStaff): com.vn.fivep.creativeplatform.partner.domain.model.PartnerStaff {
        val entity = PartnerPersistenceMapper.toEntity(staff)
        val saved = partnerStaffR2dbcRepository.save(entity)
        return PartnerPersistenceMapper.toDomain(saved)
    }

    override suspend fun findById(id: UUID): com.vn.fivep.creativeplatform.partner.domain.model.PartnerStaff? =
        partnerStaffR2dbcRepository.findById(id)?.let(PartnerPersistenceMapper::toDomain)

    override suspend fun findByPartnerId(partnerId: UUID): List<com.vn.fivep.creativeplatform.partner.domain.model.PartnerStaff> =
        partnerStaffR2dbcRepository.findByPartnerId(partnerId).map(PartnerPersistenceMapper::toDomain)

    override suspend fun findByUsername(username: String): com.vn.fivep.creativeplatform.partner.domain.model.PartnerStaff? =
        partnerStaffR2dbcRepository.findByUsername(username)?.let(PartnerPersistenceMapper::toDomain)

    override suspend fun findByEmail(email: String): com.vn.fivep.creativeplatform.partner.domain.model.PartnerStaff? =
        partnerStaffR2dbcRepository.findByEmail(email)?.let(PartnerPersistenceMapper::toDomain)

    override suspend fun findByPhone(phone: String): com.vn.fivep.creativeplatform.partner.domain.model.PartnerStaff? =
        partnerStaffR2dbcRepository.findByPhone(phone)?.let(PartnerPersistenceMapper::toDomain)
}

@Repository
class PartnerCapabilityRepositoryImpl(
    private val partnerCapabilityR2dbcRepository: PartnerCapabilityR2dbcRepository
) : PartnerCapabilityRepository {
    override suspend fun save(capability: com.vn.fivep.creativeplatform.partner.domain.model.PartnerCapability): com.vn.fivep.creativeplatform.partner.domain.model.PartnerCapability {
        val saved = partnerCapabilityR2dbcRepository.save(PartnerPersistenceMapper.toEntity(capability))
        return PartnerPersistenceMapper.toDomain(saved)
    }

    override suspend fun findForPartner(partnerId: UUID): List<com.vn.fivep.creativeplatform.partner.domain.model.PartnerCapability> =
        partnerCapabilityR2dbcRepository.findForPartner(partnerId).map(PartnerPersistenceMapper::toDomain)

    override suspend fun findForStore(partnerId: UUID, storeId: UUID): List<com.vn.fivep.creativeplatform.partner.domain.model.PartnerCapability> =
        partnerCapabilityR2dbcRepository.findForStore(partnerId, storeId).map(PartnerPersistenceMapper::toDomain)
}

@Repository
class PartnerPointPolicyRepositoryImpl(
    private val partnerPointPolicyR2dbcRepository: PartnerPointPolicyR2dbcRepository
) : PartnerPointPolicyRepository {
    override suspend fun save(policy: com.vn.fivep.creativeplatform.partner.domain.model.PartnerPointPolicy): com.vn.fivep.creativeplatform.partner.domain.model.PartnerPointPolicy {
        val saved = partnerPointPolicyR2dbcRepository.save(PartnerPersistenceMapper.toEntity(policy))
        return PartnerPersistenceMapper.toDomain(saved)
    }

    override suspend fun findActivePolicy(partnerId: UUID, storeId: UUID?): com.vn.fivep.creativeplatform.partner.domain.model.PartnerPointPolicy? =
        partnerPointPolicyR2dbcRepository.findActivePolicy(partnerId, storeId)?.let(PartnerPersistenceMapper::toDomain)

    override suspend fun findByPartner(partnerId: UUID): List<com.vn.fivep.creativeplatform.partner.domain.model.PartnerPointPolicy> =
        partnerPointPolicyR2dbcRepository.findByPartner(partnerId).map(PartnerPersistenceMapper::toDomain)
}

@Repository
class PartnerPointTransactionRepositoryImpl(
    private val partnerPointTransactionR2dbcRepository: PartnerPointTransactionR2dbcRepository
) : PartnerPointTransactionRepository {
    override suspend fun save(transaction: com.vn.fivep.creativeplatform.partner.domain.model.PartnerPointTransaction): com.vn.fivep.creativeplatform.partner.domain.model.PartnerPointTransaction {
        val saved = partnerPointTransactionR2dbcRepository.save(PartnerPersistenceMapper.toEntity(transaction))
        return PartnerPersistenceMapper.toDomain(saved)
    }

    override suspend fun findById(id: UUID): com.vn.fivep.creativeplatform.partner.domain.model.PartnerPointTransaction? =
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
    ): PagedResult<com.vn.fivep.creativeplatform.partner.domain.model.PartnerPointTransaction> {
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
    override suspend fun save(bill: com.vn.fivep.creativeplatform.partner.domain.model.PartnerBillReceipt): com.vn.fivep.creativeplatform.partner.domain.model.PartnerBillReceipt {
        val saved = partnerBillReceiptR2dbcRepository.save(PartnerPersistenceMapper.toEntity(bill))
        return PartnerPersistenceMapper.toDomain(saved)
    }

    override suspend fun findById(id: UUID): com.vn.fivep.creativeplatform.partner.domain.model.PartnerBillReceipt? =
        partnerBillReceiptR2dbcRepository.findById(id)?.let(PartnerPersistenceMapper::toDomain)

    override suspend fun findByBillNumber(partnerId: UUID, storeId: UUID, billNumber: String): com.vn.fivep.creativeplatform.partner.domain.model.PartnerBillReceipt? =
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
    override suspend fun save(draft: com.vn.fivep.creativeplatform.partner.domain.model.PartnerCampaignDraft): com.vn.fivep.creativeplatform.partner.domain.model.PartnerCampaignDraft {
        val saved = partnerCampaignDraftR2dbcRepository.save(PartnerPersistenceMapper.toEntity(draft))
        return PartnerPersistenceMapper.toDomain(saved)
    }

    override suspend fun findById(id: UUID): com.vn.fivep.creativeplatform.partner.domain.model.PartnerCampaignDraft? =
        partnerCampaignDraftR2dbcRepository.findById(id)?.let(PartnerPersistenceMapper::toDomain)

    override suspend fun search(
        partnerId: UUID?,
        state: PartnerCampaignDraftState?,
        page: Int,
        size: Int
    ): PagedResult<com.vn.fivep.creativeplatform.partner.domain.model.PartnerCampaignDraft> {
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

    override fun findFailed() =
        partnerCampaignSyncR2dbcRepository.findFailed()
            .map(PartnerPersistenceMapper::toDomain)
}

@Repository
class PartnerIssueRequestRepositoryImpl(
    private val partnerIssueRequestR2dbcRepository: PartnerIssueRequestR2dbcRepository
) : PartnerIssueRequestRepository {
    override suspend fun save(request: com.vn.fivep.creativeplatform.partner.domain.model.PartnerIssueRequest): com.vn.fivep.creativeplatform.partner.domain.model.PartnerIssueRequest {
        val saved = partnerIssueRequestR2dbcRepository.save(PartnerPersistenceMapper.toEntity(request))
        return PartnerPersistenceMapper.toDomain(saved)
    }

    override suspend fun findById(id: UUID): com.vn.fivep.creativeplatform.partner.domain.model.PartnerIssueRequest? =
        partnerIssueRequestR2dbcRepository.findById(id)?.let(PartnerPersistenceMapper::toDomain)

    override suspend fun search(
        partnerId: UUID?,
        storeId: UUID?,
        state: PartnerIssueState?,
        page: Int,
        size: Int
    ): PagedResult<com.vn.fivep.creativeplatform.partner.domain.model.PartnerIssueRequest> {
        val limit = size.coerceAtLeast(1)
        val offset = page.coerceAtLeast(0) * limit
        val items = partnerIssueRequestR2dbcRepository.search(partnerId, storeId, state?.name, limit, offset)
            .map(PartnerPersistenceMapper::toDomain)
            .toList()
        val total = partnerIssueRequestR2dbcRepository.countSearch(partnerId, storeId, state?.name)
        return PagedResult(items, total, page, limit)
    }
}
