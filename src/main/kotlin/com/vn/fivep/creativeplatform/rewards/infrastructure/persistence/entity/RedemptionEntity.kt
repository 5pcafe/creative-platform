package com.vn.fivep.creativeplatform.rewards.infrastructure.persistence.entity

import com.vn.fivep.creativeplatform.shared.infra.persistence.BaseEntity
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.annotation.ReadOnlyProperty
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

@Table("redemptions")
data class RedemptionEntity(
    @Column("issued_gift_id")
    val issuedGiftId: UUID,
    @Column("store_id")
    val storeId: UUID?,
    @Column("partner_id")
    val partnerId: UUID?,
    @Column("staff_id")
    val staffId: UUID?,
    @Column("amount")
    val amount: BigDecimal?,
    override val id: UUID? = null,

    @CreatedDate
    @ReadOnlyProperty
    @Column("created_at")
    override val createdAt: Instant? = null,

    @LastModifiedDate
    @Column("updated_at")
    override var updatedAt: Instant? = null
) : BaseEntity(id, createdAt, updatedAt)
