package com.vn.fivep.creativeplatform.partner.infrastructure.persistence.repository

import com.vn.fivep.creativeplatform.partner.infrastructure.persistence.entity.BudgetAllocationEntity
import com.vn.fivep.creativeplatform.partner.infrastructure.persistence.entity.PartnerBillReceiptEntity
import com.vn.fivep.creativeplatform.partner.infrastructure.persistence.entity.PartnerCampaignDraftEntity
import com.vn.fivep.creativeplatform.partner.infrastructure.persistence.entity.PartnerCampaignSyncEntity
import com.vn.fivep.creativeplatform.partner.infrastructure.persistence.entity.PartnerCapabilityEntity
import com.vn.fivep.creativeplatform.partner.infrastructure.persistence.entity.PartnerEntity
import com.vn.fivep.creativeplatform.partner.infrastructure.persistence.entity.PartnerIssueRequestEntity
import com.vn.fivep.creativeplatform.partner.infrastructure.persistence.entity.PartnerBudgetEntity
import com.vn.fivep.creativeplatform.partner.infrastructure.persistence.entity.PartnerBudgetRequestEntity
import com.vn.fivep.creativeplatform.partner.infrastructure.persistence.entity.PartnerBudgetTransactionEntity
import com.vn.fivep.creativeplatform.partner.infrastructure.persistence.entity.PartnerPointPolicyEntity
import com.vn.fivep.creativeplatform.partner.infrastructure.persistence.entity.PartnerPointTransactionEntity
import com.vn.fivep.creativeplatform.partner.infrastructure.persistence.entity.PartnerStaffEntity
import com.vn.fivep.creativeplatform.partner.infrastructure.persistence.entity.PartnerStoreEntity
import kotlinx.coroutines.flow.Flow
import org.springframework.data.r2dbc.repository.Query
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

interface PartnerR2dbcRepository : CoroutineCrudRepository<PartnerEntity, UUID> {

    @Query(
        """
        select * from partners
        where (:name is null or lower(name) like lower(concat('%', :name, '%')))
          and (:status is null or status = :status)
        order by created_at desc
        limit :limit offset :offset
        """
    )
    fun search(name: String?, status: String?, limit: Int, offset: Int): Flow<PartnerEntity>

    @Query(
        """
        select count(*) from partners
        where (:name is null or lower(name) like lower(concat('%', :name, '%')))
          and (:status is null or status = :status)
        """
    )
    suspend fun countSearch(name: String?, status: String?): Long
}

interface PartnerStoreR2dbcRepository : CoroutineCrudRepository<PartnerStoreEntity, UUID> {

    @Query("select * from partner_stores where partner_id = :partnerId")
    suspend fun findByPartnerId(partnerId: UUID): List<PartnerStoreEntity>

    @Query(
        """
        select * from partner_stores
        where partner_id = :partnerId
          and (:status is null or status = :status)
        order by created_at desc
        limit :limit offset :offset
        """
    )
    fun search(partnerId: UUID, status: String?, limit: Int, offset: Int): Flow<PartnerStoreEntity>

    @Query(
        """
        select count(*) from partner_stores
        where partner_id = :partnerId
          and (:status is null or status = :status)
        """
    )
    suspend fun countSearch(partnerId: UUID, status: String?): Long

    @Query("select count(*) from partner_stores where partner_id = :partnerId")
    suspend fun countByPartnerId(partnerId: UUID): Long
}

interface PartnerStaffR2dbcRepository : CoroutineCrudRepository<PartnerStaffEntity, UUID> {

    @Query("select * from partner_staff where partner_id = :partnerId")
    suspend fun findByPartnerId(partnerId: UUID): List<PartnerStaffEntity>

    @Query("select * from partner_staff where username = :username limit 1")
    suspend fun findByUsername(username: String): PartnerStaffEntity?

    @Query("select * from partner_staff where email = :email limit 1")
    suspend fun findByEmail(email: String): PartnerStaffEntity?

    @Query("select * from partner_staff where phone = :phone limit 1")
    suspend fun findByPhone(phone: String): PartnerStaffEntity?
}

interface PartnerCapabilityR2dbcRepository : CoroutineCrudRepository<PartnerCapabilityEntity, UUID> {

    @Query("select * from partner_capabilities where partner_id = :partnerId")
    suspend fun findForPartner(partnerId: UUID): List<PartnerCapabilityEntity>

    @Query("select * from partner_capabilities where partner_id = :partnerId and store_id = :storeId")
    suspend fun findForStore(partnerId: UUID, storeId: UUID): List<PartnerCapabilityEntity>
}

interface PartnerPointPolicyR2dbcRepository : CoroutineCrudRepository<PartnerPointPolicyEntity, UUID> {

    @Query(
        """
        select *
        from partner_point_policies
        where partner_id = :partnerId
        and (store_id = :storeId or store_id is null)
        and status = 'ACTIVE'
        order by store_id desc nulls last, updated_at desc
        limit 1;
        """
    )
    suspend fun findActivePolicy(partnerId: UUID, storeId: UUID?): PartnerPointPolicyEntity?

    @Query("select * from partner_point_policies where partner_id = :partnerId")
    suspend fun findByPartner(partnerId: UUID): List<PartnerPointPolicyEntity>
}

interface PartnerPointTransactionR2dbcRepository : CoroutineCrudRepository<PartnerPointTransactionEntity, UUID> {

    @Query(
        """
        select * from partner_point_transactions
        where (:partnerId is null or partner_id = :partnerId)
          and (:storeId is null or store_id = :storeId)
          and (:state is null or state = :state)
        order by created_at desc
        limit :limit offset :offset
        """
    )
    fun search(
        partnerId: UUID?,
        storeId: UUID?,
        state: String?,
        limit: Int,
        offset: Int
    ): Flow<PartnerPointTransactionEntity>

    @Query(
        """
        select count(*) from partner_point_transactions
        where (:partnerId is null or partner_id = :partnerId)
          and (:storeId is null or store_id = :storeId)
          and (:state is null or state = :state)
        """
    )
    suspend fun countSearch(partnerId: UUID?, storeId: UUID?, state: String?): Long

    @Query(
        """
        select count(*) from partner_point_transactions
        where partner_id = :partnerId
          and state = 'COMPLETED'
        """
    )
    suspend fun countCompletedByPartner(partnerId: UUID): Long

    @Query(
        """
        select coalesce(sum(points), 0) from partner_point_transactions
        where partner_id = :partnerId
          and state = 'COMPLETED'
        """
    )
    suspend fun sumCompletedPointsByPartner(partnerId: UUID): Long

    @Query(
        """
        select date_trunc('day', timezone(:zoneId, created_at))::date as day,
               coalesce(sum(amount), 0) as total_amount
        from partner_point_transactions
        where partner_id = :partnerId
          and state = 'COMPLETED'
          and created_at >= :start
          and created_at < :end
        group by day
        order by day
        """
    )
    fun sumDailyAmountByPartner(
        partnerId: UUID,
        start: Instant,
        end: Instant,
        zoneId: String
    ): Flow<PartnerDailyAmountRow>

    @Query(
        """
        select * from partner_point_transactions
        where state = 'PENDING'
          and created_at <= :timestamp
        order by created_at asc
        """
    )
    fun findPendingBefore(timestamp: Instant): Flow<PartnerPointTransactionEntity>
}

interface PartnerBillReceiptR2dbcRepository : CoroutineCrudRepository<PartnerBillReceiptEntity, UUID> {

    @Query(
        """
        select * from partner_bill_receipts
        where partner_id = :partnerId
          and store_id = :storeId
          and bill_number = :billNumber
        limit 1
        """
    )
    suspend fun findByBillNumber(partnerId: UUID, storeId: UUID, billNumber: String): PartnerBillReceiptEntity?

    @Query("select * from partner_bill_receipts where state = :state")
    fun findByState(state: String): Flow<PartnerBillReceiptEntity>
}

interface PartnerCampaignDraftR2dbcRepository : CoroutineCrudRepository<PartnerCampaignDraftEntity, UUID> {

    @Query(
        """
        select * from partner_campaign_drafts
        where (:partnerId is null or partner_id = :partnerId)
          and (:state is null or state = :state)
        order by created_at desc
        limit :limit offset :offset
        """
    )
    fun search(partnerId: UUID?, state: String?, limit: Int, offset: Int): Flow<PartnerCampaignDraftEntity>

    @Query(
        """
        select count(*) from partner_campaign_drafts
        where (:partnerId is null or partner_id = :partnerId)
          and (:state is null or state = :state)
        """
    )
    suspend fun countSearch(partnerId: UUID?, state: String?): Long
}

interface PartnerCampaignSyncR2dbcRepository : CoroutineCrudRepository<PartnerCampaignSyncEntity, UUID> {

    @Query("select * from partner_campaign_sync where draft_id = :draftId limit 1")
    suspend fun findByDraftId(draftId: UUID): PartnerCampaignSyncEntity?

    @Query("select * from partner_campaign_sync where campaign_id = :campaignId limit 1")
    suspend fun findByCampaignId(campaignId: UUID): PartnerCampaignSyncEntity?

    @Query("select * from partner_campaign_sync where status = 'SYNC_FAILED'")
    fun findFailed(): Flow<PartnerCampaignSyncEntity>
}

interface PartnerIssueRequestR2dbcRepository : CoroutineCrudRepository<PartnerIssueRequestEntity, UUID> {

    @Query(
        """
        select * from partner_issue_requests
        where (:partnerId is null or partner_id = :partnerId)
          and (:storeId is null or store_id = :storeId)
          and (:state is null or state = :state)
        order by created_at desc
        limit :limit offset :offset
        """
    )
    fun search(
        partnerId: UUID?,
        storeId: UUID?,
        state: String?,
        limit: Int,
        offset: Int
    ): Flow<PartnerIssueRequestEntity>

    @Query(
        """
        select count(*) from partner_issue_requests
        where (:partnerId is null or partner_id = :partnerId)
          and (:storeId is null or store_id = :storeId)
          and (:state is null or state = :state)
        """
    )
    suspend fun countSearch(partnerId: UUID?, storeId: UUID?, state: String?): Long
}

interface PartnerBudgetR2dbcRepository : CoroutineCrudRepository<PartnerBudgetEntity, UUID> {

    @Query("select * from partner_budgets where partner_id = :partnerId order by created_at desc")
    suspend fun listByPartner(partnerId: UUID): List<PartnerBudgetEntity>
}

interface PartnerBudgetTransactionR2dbcRepository : CoroutineCrudRepository<PartnerBudgetTransactionEntity, UUID> {

    @Query(
        """
        select * from partner_budget_transactions
        where allocation_id = :allocationId
        order by created_at asc
        """
    )
    suspend fun findByAllocationId(allocationId: UUID): List<PartnerBudgetTransactionEntity>

    @Query(
        """
        select * from partner_budget_transactions
        where budget_id = :budgetId
        order by created_at desc
        limit :limit offset :offset
        """
    )
    fun searchByBudget(budgetId: UUID, limit: Int, offset: Int): Flow<PartnerBudgetTransactionEntity>

    @Query("select count(*) from partner_budget_transactions where budget_id = :budgetId")
    suspend fun countByBudget(budgetId: UUID): Long
}

interface BudgetAllocationR2dbcRepository : CoroutineCrudRepository<BudgetAllocationEntity, UUID> {

    @Query("select * from budget_allocations where campaign_id = :campaignId and state = 'ACTIVE' limit 1")
    suspend fun findActiveByCampaign(campaignId: UUID): BudgetAllocationEntity?

    @Query("select * from budget_allocations where state = 'ACTIVE'")
    fun findActive(): Flow<BudgetAllocationEntity>

    @Query(
        """
        select * from budget_allocations
        where (:budgetId is null or budget_id = :budgetId)
          and (:partnerId is null or partner_id = :partnerId)
        order by created_at desc
        limit :limit offset :offset
        """
    )
    fun search(budgetId: UUID?, partnerId: UUID?, limit: Int, offset: Int): Flow<BudgetAllocationEntity>

    @Query(
        """
        select count(*) from budget_allocations
        where (:budgetId is null or budget_id = :budgetId)
          and (:partnerId is null or partner_id = :partnerId)
        """
    )
    suspend fun countSearch(budgetId: UUID?, partnerId: UUID?): Long
}

interface PartnerBudgetRequestR2dbcRepository : CoroutineCrudRepository<PartnerBudgetRequestEntity, UUID> {

    @Query(
        """
        select * from partner_budget_requests
        where (:partnerId is null or partner_id = :partnerId)
          and (:state is null or state = :state)
        order by created_at desc
        limit :limit offset :offset
        """
    )
    fun search(partnerId: UUID?, state: String?, limit: Int, offset: Int): Flow<PartnerBudgetRequestEntity>

    @Query(
        """
        select count(*) from partner_budget_requests
        where (:partnerId is null or partner_id = :partnerId)
          and (:state is null or state = :state)
        """
    )
    suspend fun countSearch(partnerId: UUID?, state: String?): Long
}

data class PartnerDailyAmountRow(
    @Column("day")
    val day: LocalDate,
    @Column("total_amount")
    val totalAmount: Long
)
