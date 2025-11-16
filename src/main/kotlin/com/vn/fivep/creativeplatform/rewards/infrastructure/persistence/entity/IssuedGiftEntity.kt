package com.vn.fivep.creativeplatform.rewards.infrastructure.persistence.entity

import com.vn.fivep.creativeplatform.shared.infra.persistence.BaseEntity
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.annotation.ReadOnlyProperty
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.Instant
import java.util.UUID

@Table("issued_gifts")
data class IssuedGiftEntity(
    @Column("user_id")
    val userId: String,
    @Column("campaign_id")
    val campaignId: UUID,
    @Column("gift_type_id")
    val giftTypeId: UUID,
    @Column("code")
    val code: String?,
    @Column("gift_name")
    val giftName: String?,
    @Column("gift_description")
    val giftDescription: String?,
    @Column("gift_ref_id")
    val giftRefId: String?,
    @Column("gift_ref_name")
    val giftRefName: String?,
    @Column("image_url")
    val imageUrl: String?,
    @Column("state")
    val state: String,
    @Column("issued_at")
    val issuedAt: Instant,
    @Column("activated_at")
    val activatedAt: Instant?,
    @Column("redeemed_at")
    val redeemedAt: Instant?,
    @Column("expires_at")
    val expiresAt: Instant?,
    @Column("partner_id")
    val partnerId: UUID?,
    @Column("store_id")
    val storeId: UUID?,
    @Column("staff_id")
    val staffId: UUID?,
    @Column("bill_id")
    val billId: UUID?,
    @Column("bill_amount")
    val billAmount: Long?,
    @Column("condition_json")
    val conditionJson: String?,
    override val id: UUID? = null,

    @CreatedDate
    @ReadOnlyProperty
    @Column("created_at")
    override val createdAt: Instant? = null,

    @LastModifiedDate
    @Column("updated_at")
    override var updatedAt: Instant? = null
) : BaseEntity(id, createdAt, updatedAt)
