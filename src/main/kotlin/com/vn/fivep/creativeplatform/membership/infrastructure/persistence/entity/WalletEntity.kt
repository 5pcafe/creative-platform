package com.vn.fivep.creativeplatform.membership.infrastructure.persistence.entity

import com.vn.fivep.creativeplatform.shared.infra.persistence.BaseEntity
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.annotation.ReadOnlyProperty
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.Instant
import java.util.UUID

@Table("wallets")
data class WalletEntity(
    @Column("user_id")
    val userId: String,
    @Column("available_points")
    val availablePoints: Long,
    @Column("redeemed_points")
    val redeemedPoints: Long,
    @Column("lifetime_accrued")
    val lifetimeAccrued: Long,
    override val id: UUID? = null,

    @CreatedDate
    @ReadOnlyProperty
    @Column("created_at")
    override val createdAt: Instant? = null,

    @LastModifiedDate
    @Column("updated_at")
    override var updatedAt: Instant? = null
) : BaseEntity(id, createdAt, updatedAt)
