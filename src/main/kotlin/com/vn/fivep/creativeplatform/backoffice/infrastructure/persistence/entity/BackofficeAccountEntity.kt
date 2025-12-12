package com.vn.fivep.creativeplatform.backoffice.infrastructure.persistence.entity

import com.vn.fivep.creativeplatform.shared.infra.persistence.BaseEntity
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.annotation.ReadOnlyProperty
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.Instant
import java.util.UUID

@Table("backoffice_accounts")
data class BackofficeAccountEntity(
    @Column("username")
    val username: String,
    @Column("full_name")
    val fullName: String,
    @Column("email")
    val email: String,
    @Column("password_hash")
    val passwordHash: String,
    @Column("role")
    val role: String,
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
