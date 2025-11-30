package com.vn.fivep.creativeplatform.partner.infrastructure.persistence.entity

import com.vn.fivep.creativeplatform.shared.infra.persistence.BaseEntity
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.annotation.ReadOnlyProperty
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.Instant
import java.util.UUID

@Table("partners")
data class PartnerEntity(
    @Column("name")
    val name: String,
    @Column("status")
    val status: String,
    @Column("contact_email")
    val contactEmail: String?,
    @Column("contact_phone")
    val contactPhone: String?,
    @Column("logo_url")
    val logoUrl: String?,
    @Column("industry")
    val industry: String?,
    @Column("default_service_ids_json")
    val defaultServiceIdsJson: String,
    override val id: UUID? = null,
    @CreatedDate
    @ReadOnlyProperty
    @Column("created_at")
    override val createdAt: Instant? = null,
    @LastModifiedDate
    @Column("updated_at")
    override var updatedAt: Instant? = null
) : BaseEntity(id, createdAt, updatedAt)

@Table("partner_stores")
data class PartnerStoreEntity(
    @Column("partner_id")
    val partnerId: UUID,
    @Column("name")
    val name: String,
    @Column("status")
    val status: String,
    @Column("address")
    val address: String?,
    @Column("latitude")
    val latitude: Double?,
    @Column("longitude")
    val longitude: Double?,
    @Column("contact_name")
    val contactName: String?,
    @Column("contact_phone")
    val contactPhone: String?,
    @Column("contact_email")
    val contactEmail: String?,
    @Column("opening_hours")
    val openingHours: String?,
    @Column("images_json")
    val imagesJson: String,
    override val id: UUID? = null,
    @CreatedDate
    @ReadOnlyProperty
    @Column("created_at")
    override val createdAt: Instant? = null,
    @LastModifiedDate
    @Column("updated_at")
    override var updatedAt: Instant? = null
) : BaseEntity(id, createdAt, updatedAt)

@Table("partner_staff")
data class PartnerStaffEntity(
    @Column("partner_id")
    val partnerId: UUID,
    @Column("username")
    val username: String,
    @Column("full_name")
    val fullName: String,
    @Column("email")
    val email: String?,
    @Column("phone")
    val phone: String?,
    @Column("password_hash")
    val passwordHash: String,
    @Column("role")
    val role: String,
    @Column("store_ids")
    val storeIds: String,
    @Column("status")
    val status: String,
    @Column("capabilities")
    val capabilities: String,
    override val id: UUID? = null,
    @CreatedDate
    @ReadOnlyProperty
    @Column("created_at")
    override val createdAt: Instant? = null,
    @LastModifiedDate
    @Column("updated_at")
    override var updatedAt: Instant? = null
) : BaseEntity(id, createdAt, updatedAt)

@Table("partner_capabilities")
data class PartnerCapabilityEntity(
    @Column("partner_id")
    val partnerId: UUID,
    @Column("store_id")
    val storeId: UUID?,
    @Column("flags")
    val flags: String,
    @Column("effective_at")
    val effectiveAt: Instant,
    @Column("expires_at")
    val expiresAt: Instant?,
    override val id: UUID? = null,
    @CreatedDate
    @ReadOnlyProperty
    @Column("created_at")
    override val createdAt: Instant? = null,
    @LastModifiedDate
    @Column("updated_at")
    override var updatedAt: Instant? = null
) : BaseEntity(id, createdAt, updatedAt)

@Table("partner_point_policies")
data class PartnerPointPolicyEntity(
    @Column("partner_id")
    val partnerId: UUID,
    @Column("store_id")
    val storeId: UUID?,
    @Column("min_bill_amount")
    val minBillAmount: Long,
    @Column("step_amount")
    val stepAmount: Long,
    @Column("point_per_step")
    val pointPerStep: Long,
    @Column("multiplier")
    val multiplier: Double,
    @Column("max_points_per_bill")
    val maxPointsPerBill: Long?,
    @Column("status")
    val status: String,
    override val id: UUID? = null,
    @CreatedDate
    @ReadOnlyProperty
    @Column("created_at")
    override val createdAt: Instant? = null,
    @LastModifiedDate
    @Column("updated_at")
    override var updatedAt: Instant? = null
) : BaseEntity(id, createdAt, updatedAt)

@Table("partner_point_transactions")
data class PartnerPointTransactionEntity(
    @Column("partner_id")
    val partnerId: UUID,
    @Column("store_id")
    val storeId: UUID?,
    @Column("staff_id")
    val staffId: UUID?,
    @Column("bill_id")
    val billId: UUID?,
    @Column("bill_number")
    val billNumber: String?,
    @Column("user_id")
    val userId: String,
    @Column("points")
    val points: Long,
    @Column("amount")
    val amount: Long,
    @Column("type")
    val type: String,
    @Column("state")
    val state: String,
    @Column("wallet_operation_id")
    val walletOperationId: UUID?,
    @Column("correlation_id")
    val correlationId: UUID?,
    override val id: UUID? = null,
    @CreatedDate
    @ReadOnlyProperty
    @Column("created_at")
    override val createdAt: Instant? = null,
    @LastModifiedDate
    @Column("updated_at")
    override var updatedAt: Instant? = null
) : BaseEntity(id, createdAt, updatedAt)

@Table("partner_bill_receipts")
data class PartnerBillReceiptEntity(
    @Column("partner_id")
    val partnerId: UUID,
    @Column("store_id")
    val storeId: UUID,
    @Column("staff_id")
    val staffId: UUID?,
    @Column("user_id")
    val userId: String,
    @Column("bill_number")
    val billNumber: String,
    @Column("bill_date")
    val billDate: Instant,
    @Column("amount")
    val amount: Long,
    @Column("state")
    val state: String,
    @Column("point_transaction_id")
    val pointTransactionId: UUID?,
    override val id: UUID? = null,
    @CreatedDate
    @ReadOnlyProperty
    @Column("created_at")
    override val createdAt: Instant? = null,
    @LastModifiedDate
    @Column("updated_at")
    override var updatedAt: Instant? = null
) : BaseEntity(id, createdAt, updatedAt)

@Table("partner_campaign_drafts")
data class PartnerCampaignDraftEntity(
    @Column("partner_id")
    val partnerId: UUID,
    @Column("store_ids")
    val storeIds: String,
    @Column("gift_template")
    val giftTemplate: String,
    @Column("campaign_template")
    val campaignTemplate: String,
    @Column("notes")
    val notes: String?,
    @Column("state")
    val state: String,
    @Column("funding_mode")
    val fundingMode: String,
    @Column("budget_id")
    val budgetId: UUID?,
    @Column("budget_allocation_id")
    val budgetAllocationId: UUID?,
    @Column("budget_amount")
    val budgetAmount: Long?,
    @Column("created_by")
    val createdBy: UUID,
    @Column("updated_by")
    val updatedBy: UUID,
    override val id: UUID? = null,
    @CreatedDate
    @ReadOnlyProperty
    @Column("created_at")
    override val createdAt: Instant? = null,
    @LastModifiedDate
    @Column("updated_at")
    override var updatedAt: Instant? = null
) : BaseEntity(id, createdAt, updatedAt)

@Table("partner_campaign_sync")
data class PartnerCampaignSyncEntity(
    @Column("draft_id")
    val draftId: UUID,
    @Column("partner_id")
    val partnerId: UUID,
    @Column("gift_type_id")
    val giftTypeId: UUID?,
    @Column("campaign_id")
    val campaignId: UUID?,
    @Column("funding_mode")
    val fundingMode: String,
    @Column("budget_allocation_id")
    val budgetAllocationId: UUID?,
    @Column("status")
    val status: String,
    @Column("last_error")
    val lastError: String?,
    @Column("settled_at")
    val settledAt: Instant?,
    override val id: UUID? = null,
    @CreatedDate
    @ReadOnlyProperty
    @Column("created_at")
    override val createdAt: Instant? = null,
    @LastModifiedDate
    @Column("updated_at")
    override var updatedAt: Instant? = null
) : BaseEntity(id, createdAt, updatedAt)

@Table("partner_issue_requests")
data class PartnerIssueRequestEntity(
    @Column("partner_id")
    val partnerId: UUID,
    @Column("store_id")
    val storeId: UUID?,
    @Column("staff_id")
    val staffId: UUID?,
    @Column("campaign_id")
    val campaignId: UUID,
    @Column("user_id")
    val userId: String,
    @Column("bill_id")
    val billId: UUID?,
    @Column("bill_amount")
    val billAmount: Long?,
    @Column("issue_type")
    val issueType: String,
    @Column("state")
    val state: String,
    @Column("issued_gift_id")
    val issuedGiftId: UUID?,
    override val id: UUID? = null,
    @CreatedDate
    @ReadOnlyProperty
    @Column("created_at")
    override val createdAt: Instant? = null,
    @LastModifiedDate
    @Column("updated_at")
    override var updatedAt: Instant? = null
) : BaseEntity(id, createdAt, updatedAt)

@Table("partner_budgets")
data class PartnerBudgetEntity(
    @Column("partner_id")
    val partnerId: UUID,
    @Column("name")
    val name: String,
    @Column("currency")
    val currency: String,
    @Column("conversion_rate_to_platform_unit")
    val conversionRateToPlatformUnit: Double,
    @Column("total_amount")
    val totalAmount: Long,
    @Column("reserved_amount")
    val reservedAmount: Long,
    @Column("used_amount")
    val usedAmount: Long,
    @Column("tags_json")
    val tagsJson: String,
    override val id: UUID? = null,
    @CreatedDate
    @ReadOnlyProperty
    @Column("created_at")
    override val createdAt: Instant? = null,
    @LastModifiedDate
    @Column("updated_at")
    override var updatedAt: Instant? = null
) : BaseEntity(id, createdAt, updatedAt)

@Table("partner_budget_transactions")
data class PartnerBudgetTransactionEntity(
    @Column("partner_id")
    val partnerId: UUID,
    @Column("budget_id")
    val budgetId: UUID,
    @Column("allocation_id")
    val allocationId: UUID?,
    @Column("campaign_id")
    val campaignId: UUID?,
    @Column("budget_request_id")
    val budgetRequestId: UUID?,
    @Column("reason")
    val reason: String?,
    @Column("type")
    val type: String,
    @Column("amount")
    val amount: Long,
    @Column("currency")
    val currency: String,
    override val id: UUID? = null,
    @CreatedDate
    @ReadOnlyProperty
    @Column("created_at")
    override val createdAt: Instant? = null,
    @LastModifiedDate
    @Column("updated_at")
    override var updatedAt: Instant? = null
) : BaseEntity(id, createdAt, updatedAt)

@Table("budget_allocations")
data class BudgetAllocationEntity(
    @Column("partner_id")
    val partnerId: UUID,
    @Column("budget_id")
    val budgetId: UUID,
    @Column("campaign_draft_id")
    val campaignDraftId: UUID,
    @Column("campaign_id")
    val campaignId: UUID?,
    @Column("allocated_amount")
    val allocatedAmount: Long,
    @Column("consumed_amount")
    val consumedAmount: Long,
    @Column("budget_currency")
    val budgetCurrency: String,
    @Column("conversion_rate_to_platform_unit")
    val conversionRateToPlatformUnit: Double,
    @Column("platform_total")
    val platformTotal: Long,
    @Column("unit_price")
    val unitPrice: Long,
    @Column("total_stock")
    val totalStock: Long,
    @Column("state")
    val state: String,
    override val id: UUID? = null,
    @CreatedDate
    @ReadOnlyProperty
    @Column("created_at")
    override val createdAt: Instant? = null,
    @LastModifiedDate
    @Column("updated_at")
    override var updatedAt: Instant? = null
) : BaseEntity(id, createdAt, updatedAt)

@Table("partner_budget_requests")
data class PartnerBudgetRequestEntity(
    @Column("partner_id")
    val partnerId: UUID,
    @Column("budget_id")
    val budgetId: UUID?,
    @Column("budget_name")
    val budgetName: String?,
    @Column("requested_amount")
    val requestedAmount: Long,
    @Column("currency")
    val currency: String,
    @Column("purpose")
    val purpose: String?,
    @Column("rejection_reason")
    val rejectionReason: String?,
    @Column("state")
    val state: String,
    @Column("reviewer_id")
    val reviewerId: UUID?,
    @Column("reviewed_at")
    val reviewedAt: Instant?,
    override val id: UUID? = null,
    @CreatedDate
    @ReadOnlyProperty
    @Column("created_at")
    override val createdAt: Instant? = null,
    @LastModifiedDate
    @Column("updated_at")
    override var updatedAt: Instant? = null
) : BaseEntity(id, createdAt, updatedAt)
