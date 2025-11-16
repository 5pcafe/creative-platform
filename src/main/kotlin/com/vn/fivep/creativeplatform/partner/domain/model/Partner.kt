package com.vn.fivep.creativeplatform.partner.domain.model

import java.time.Instant
import java.util.UUID

enum class PartnerStatus {
    ONBOARDING,
    ACTIVE,
    SUSPENDED
}

data class Partner(
    val id: UUID? = null,
    val name: String,
    val status: PartnerStatus = PartnerStatus.ONBOARDING,
    val contactEmail: String? = null,
    val contactPhone: String? = null,
    val logoUrl: String? = null,
    val industry: String? = null,
    val defaultServiceIds: List<String> = emptyList(),
    val createdAt: Instant? = null,
    val updatedAt: Instant? = null
) {
    fun activate(): Partner = copy(status = PartnerStatus.ACTIVE)

    fun suspend(): Partner = copy(status = PartnerStatus.SUSPENDED)

    fun updateName(newName: String): Partner = copy(name = newName)
}
