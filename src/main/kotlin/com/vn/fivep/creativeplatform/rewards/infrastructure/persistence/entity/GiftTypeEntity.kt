package com.vn.fivep.creativeplatform.rewards.infrastructure.persistence.entity

import com.vn.fivep.creativeplatform.shared.infra.persistence.BaseEntity
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.annotation.ReadOnlyProperty
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.Instant
import java.util.UUID

@Table("gift_types")
data class GiftTypeEntity(
    @Column("name")
    val name: String,
    @Column("description")
    val description: String?,
    @Column("code")
    val code: String,
    @Column("image_url")
    val imageUrl: String?,
    @Column("kind")
    val kind: String,
    @Column("condition_json")
    val conditionJson: String,
    @Column("discount_max_amount")
    val discountMaxAmount: Long?,
    @Column("discount_percent")
    val discountPercent: Int?,
    @Column("min_bill_amount")
    val minBillAmount: Long?,
    @Column("user_guide")
    val userGuide: String?,
    override val id: UUID? = null,

    @CreatedDate
    @ReadOnlyProperty
    @Column("created_at")
    override val createdAt: Instant? = null,

    @LastModifiedDate
    @Column("updated_at")
    override var updatedAt: Instant? = null
) : BaseEntity(id, createdAt, updatedAt)
