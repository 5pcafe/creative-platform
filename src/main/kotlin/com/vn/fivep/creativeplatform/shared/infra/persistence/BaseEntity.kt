package com.vn.fivep.creativeplatform.shared.infra.persistence

import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.annotation.ReadOnlyProperty
import java.time.Instant
import java.util.UUID

open class BaseEntity(
    @Id open val id: UUID? = null,

    @CreatedDate
    @ReadOnlyProperty
    open val createdAt: Instant? = null,

    @LastModifiedDate
    open val updatedAt: Instant? = null
)
