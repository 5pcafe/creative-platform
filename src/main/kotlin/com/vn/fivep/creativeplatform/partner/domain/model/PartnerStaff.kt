package com.vn.fivep.creativeplatform.partner.domain.model

import java.time.Instant
import java.util.UUID

enum class PartnerStaffRole {
    OWNER,
    MANAGER,
    CASHIER,
    VIEWER
}

enum class PartnerStaffStatus {
    INVITED,
    ACTIVE,
    SUSPENDED
}

data class PartnerStaff(
    val id: UUID? = null,
    val partnerId: UUID,
    val username: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val passwordHash: String,
    val role: PartnerStaffRole,
    val storeIds: Set<UUID> = emptySet(),
    val status: PartnerStaffStatus = PartnerStaffStatus.INVITED,
    val capabilities: Set<PartnerCapabilityFlag> = emptySet(),
    val createdAt: Instant? = null,
    val updatedAt: Instant? = null
) {
    fun activate(): PartnerStaff = copy(status = PartnerStaffStatus.ACTIVE)

    fun suspend(): PartnerStaff = copy(status = PartnerStaffStatus.SUSPENDED)

    fun assignStores(newStoreIds: Set<UUID>): PartnerStaff = copy(storeIds = newStoreIds)

    fun updateRole(newRole: PartnerStaffRole): PartnerStaff = copy(role = newRole)
}
