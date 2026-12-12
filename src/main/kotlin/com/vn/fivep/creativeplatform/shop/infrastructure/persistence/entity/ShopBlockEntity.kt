package com.vn.fivep.creativeplatform.shop.infrastructure.persistence.entity

import com.vn.fivep.creativeplatform.shared.infra.persistence.BaseEntity
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.annotation.ReadOnlyProperty
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.Instant
import java.util.UUID

@Table("shop_blocks")
data class ShopBlockEntity(
    @Column("title")
    val title: String,
    @Column("description")
    val description: String?,
    @Column("priority")
    val priority: Int,
    @Column("status")
    val status: String,
    @Column("filter_condition")
    val filterCondition: String,
    @Column("campaign_ids_json")
    val campaignIdsJson: String,
    @Column("service_ids_json")
    val serviceIdsJson: String,
    @Column("partner_id")
    val partnerId: UUID?,
    @Column("store_ids_json")
    val storeIdsJson: String,
    @Column("start_at")
    val startAt: Instant?,
    @Column("end_at")
    val endAt: Instant?,
    override val id: UUID? = null,

    @CreatedDate
    @ReadOnlyProperty
    @Column("created_at")
    override val createdAt: Instant? = null,

    @LastModifiedDate
    @Column("updated_at")
    override var updatedAt: Instant? = null
) : BaseEntity(id, createdAt, updatedAt)
