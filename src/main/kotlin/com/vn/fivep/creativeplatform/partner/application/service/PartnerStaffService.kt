package com.vn.fivep.creativeplatform.partner.application.service

import com.vn.fivep.creativeplatform.partner.application.security.PartnerPermissionService
import com.vn.fivep.creativeplatform.partner.application.security.PartnerPrincipal
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerStaff
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerStaffStatus
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerStaffRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class PartnerStaffService(
    private val partnerStaffRepository: PartnerStaffRepository,
    private val passwordEncoder: PasswordEncoder,
    private val permissionService: PartnerPermissionService
) {

    suspend fun createStaff(command: CreateStaffCommand, principal: PartnerPrincipal? = null): PartnerStaff {
        if (principal != null && !permissionService.canManagePartner(command.partnerId, principal)) {
            error("Not allowed to manage staff")
        }
        val staff = PartnerStaff(
            partnerId = command.partnerId,
            username = command.username,
            passwordHash = passwordEncoder.encode(command.rawPassword),
            role = command.role,
            storeIds = command.storeIds,
            status = PartnerStaffStatus.ACTIVE,
            capabilities = command.capabilities
        )
        return partnerStaffRepository.save(staff)
    }

    suspend fun updateStaff(id: UUID, command: UpdateStaffCommand, principal: PartnerPrincipal? = null): PartnerStaff {
        val existing = partnerStaffRepository.findById(id) ?: error("Staff not found")
        if (principal != null && !permissionService.canManagePartner(existing.partnerId, principal)) {
            error("Not allowed to manage staff")
        }
        val updated = existing.copy(
            role = command.role,
            storeIds = command.storeIds,
            capabilities = command.capabilities
        )
        return partnerStaffRepository.save(updated)
    }

    suspend fun suspendStaff(id: UUID, principal: PartnerPrincipal? = null): PartnerStaff {
        val existing = partnerStaffRepository.findById(id) ?: error("Staff not found")
        if (principal != null && !permissionService.canManagePartner(existing.partnerId, principal)) {
            error("Not allowed to manage staff")
        }
        return partnerStaffRepository.save(existing.copy(status = PartnerStaffStatus.SUSPENDED))
    }

    suspend fun activateStaff(id: UUID): PartnerStaff {
        val existing = partnerStaffRepository.findById(id) ?: error("Staff not found")
        return partnerStaffRepository.save(existing.copy(status = PartnerStaffStatus.ACTIVE))
    }

    suspend fun findById(id: UUID): PartnerStaff? = partnerStaffRepository.findById(id)

    suspend fun listByPartner(partnerId: UUID): List<PartnerStaff> =
        partnerStaffRepository.findByPartnerId(partnerId)
}
