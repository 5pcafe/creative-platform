package com.vn.fivep.creativeplatform.membership.infrastructure.persistence.entity

import com.vn.fivep.creativeplatform.shared.infra.persistence.BaseEntity
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.annotation.ReadOnlyProperty
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.Instant
import java.util.UUID

@Table("wallet_transactions")
data class WalletTransactionEntity(
    @Column("wallet_id")
    val walletId: UUID,
    @Column("type")
    val type: String,
    @Column("points")
    val points: Long,
    @Column("reason")
    val reason: String,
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
