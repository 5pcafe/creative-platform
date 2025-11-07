package com.vn.fivep.creativeplatform.challenge.infrastructure.persistence.entity

import com.vn.fivep.creativeplatform.shared.infra.persistence.BaseEntity
import org.springframework.data.relational.core.mapping.Table
import org.springframework.data.relational.core.mapping.Column
import java.time.Instant
import java.util.UUID

@Table("question_sets")
data class QuestionSetEntity(
    @Column("title")
    val title: String,
    @Column("description")
    val description: String,

    @Column("banner")
    val banner: String?,

    @Column("objective")
    val objective: String,
    @Column("status")
    val status: String,
    @Column("groups")
    val group: Set<String>,
    val priority: Int,
    @Column("hide_on_challenge")
    val hideOnChallenge: Boolean = false,

    override val id: UUID? = null,
    override val createdAt: Instant? = null,
    override val updatedAt: Instant? = null,
) : BaseEntity(id, createdAt, updatedAt)
