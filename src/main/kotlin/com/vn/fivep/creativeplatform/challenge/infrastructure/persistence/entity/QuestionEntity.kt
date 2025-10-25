package com.vn.fivep.creativeplatform.challenge.infrastructure.persistence.entity

import com.vn.fivep.creativeplatform.shared.infra.persistence.BaseEntity
import org.springframework.data.relational.core.mapping.Table
import org.springframework.data.relational.core.mapping.Column
import java.time.Instant
import java.util.UUID

@Table("questions")
data class QuestionEntity(
    @Column("question_set_id")
    val questionSetId: UUID,

    @Column("type")
    val type: String,
    @Column("prompt")
    val prompt: String,
    @Column("position")
    val position: Int,
    @Column("content_json")
    val contentJson: String,

    override val id: UUID? = null,
    override val createdAt: Instant? = null,
    override val updatedAt: Instant? = null,
) : BaseEntity(id, createdAt, updatedAt)