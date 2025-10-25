package com.vn.fivep.creativeplatform.challenge.infrastructure.persistence.entity

import com.vn.fivep.creativeplatform.shared.infra.persistence.BaseEntity
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.annotation.ReadOnlyProperty
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.Instant
import java.util.UUID

@Table("submissions")
data class SubmissionEntity(
    @Column("question_set_id")
    val questionSetId: UUID,
    @Column("user_id")
    val userId: String?,
    @Column("state")
    val state: String,
    @Column("started_at")
    val startedAt: Instant,
    @Column("submitted_at")
    val submittedAt: Instant?,
    @Column("evaluated_at")
    val evaluatedAt: Instant?,
    @Column("score")
    val score: Int?,
    @Column("feedback")
    val feedback: String?,
    @Column("answers_json")
    val answersJson: String,
    override val id: UUID? = null,

    @CreatedDate
    @ReadOnlyProperty
    @Column("created_at")
    override val createdAt: Instant? = null,

    @LastModifiedDate
    @Column("updated_at")
    override var updatedAt: Instant? = null,
) : BaseEntity(id, createdAt, updatedAt)
