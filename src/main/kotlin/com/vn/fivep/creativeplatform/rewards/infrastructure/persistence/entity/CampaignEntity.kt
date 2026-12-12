package com.vn.fivep.creativeplatform.rewards.infrastructure.persistence.entity

import com.vn.fivep.creativeplatform.shared.infra.persistence.BaseEntity
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.annotation.ReadOnlyProperty
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.Instant
import java.util.UUID

@Table("campaigns")
data class CampaignEntity(
    @Column("gift_type_id")
    val giftTypeId: UUID,
    @Column("name")
    val name: String,
    @Column("source")
    val source: String,
    @Column("partner_id")
    val partnerId: UUID?,
    @Column("start_at")
    val startAt: Instant?,
    @Column("end_at")
    val endAt: Instant?,
    @Column("per_user_limit")
    val perUserLimit: Int?,
    @Column("status")
    val status: String,
    @Column("total_stock")
    val totalStock: Long?,
    @Column("price")
    val price: Long,
    @Column("gift_expiry_type")
    val giftExpiryType: String?,
    @Column("gift_expiry_value")
    val giftExpiryValue: Long?,
    @Column("total_claimed")
    val totalClaimed: Long,
    override val id: UUID? = null,

    @CreatedDate
    @ReadOnlyProperty
    @Column("created_at")
    override val createdAt: Instant? = null,

    @LastModifiedDate
    @Column("updated_at")
    override var updatedAt: Instant? = null
) : BaseEntity(id, createdAt, updatedAt)
