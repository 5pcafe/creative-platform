package com.vn.fivep.creativeplatform.partner.domain.model

import java.time.Instant
import java.util.UUID

enum class PartnerStoreStatus {
    ACTIVE,
    INACTIVE,
    SUSPENDED
}

data class PartnerStore(
    val id: UUID? = null,
    val partnerId: UUID,
    val name: String,
    val status: PartnerStoreStatus = PartnerStoreStatus.ACTIVE,
    val address: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val contactName: String? = null,
    val contactPhone: String? = null,
    val contactEmail: String? = null,
    val openingHours: String? = null,
    val images: List<String> = emptyList(),
    val createdAt: Instant? = null,
    val updatedAt: Instant? = null
) {
    fun rename(newName: String): PartnerStore = copy(name = newName)

    fun suspend(): PartnerStore = copy(status = PartnerStoreStatus.SUSPENDED)

    fun activate(): PartnerStore = copy(status = PartnerStoreStatus.ACTIVE)
}
