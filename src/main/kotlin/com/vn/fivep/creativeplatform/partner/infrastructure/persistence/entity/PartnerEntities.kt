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
    @Column("status")
    val status: String,
    @Column("last_error")
    val lastError: String?,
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
