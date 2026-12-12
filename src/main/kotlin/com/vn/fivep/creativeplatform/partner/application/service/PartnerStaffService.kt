package com.vn.fivep.creativeplatform.partner.application.service

import com.vn.fivep.creativeplatform.partner.application.security.PartnerPermissionService
import com.vn.fivep.creativeplatform.partner.application.security.PartnerPrincipal
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerStaff
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerStaffStatus
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerStaffRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import java.text.Normalizer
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
        require(command.fullName.isNotBlank()) { "Full name is required" }
        require(command.email.isNotBlank()) { "Email is required" }
        require(command.phone.isNotBlank()) { "Phone number is required" }
        val normalizedEmail = normalizeEmail(command.email)
        val normalizedPhone = normalizePhone(command.phone)
        ensureContactUnique(normalizedEmail, normalizedPhone, null)
        val username = generateUniqueUsername(command.fullName)
        val staff = PartnerStaff(
            partnerId = command.partnerId,
            username = username,
            fullName = command.fullName.trim(),
            email = normalizedEmail,
            phone = normalizedPhone,
            passwordHash = checkNotNull(passwordEncoder.encode(command.rawPassword)) { "Password encoder returned null" },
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
        require(command.fullName.isNotBlank()) { "Full name is required" }
        require(command.email.isNotBlank()) { "Email is required" }
        require(command.phone.isNotBlank()) { "Phone number is required" }
        val normalizedEmail = normalizeEmail(command.email)
        val normalizedPhone = normalizePhone(command.phone)
        ensureContactUnique(normalizedEmail, normalizedPhone, existing.id)
        val capabilities = if (command.capabilities.isEmpty()) existing.capabilities else command.capabilities
        val updated = existing.copy(
            fullName = command.fullName.trim(),
            email = normalizedEmail,
            phone = normalizedPhone,
            role = command.role,
            storeIds = command.storeIds,
            capabilities = capabilities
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

    suspend fun activateStaff(id: UUID, principal: PartnerPrincipal? = null): PartnerStaff {
        val existing = partnerStaffRepository.findById(id) ?: error("Staff not found")
        if (principal != null && !permissionService.canManagePartner(existing.partnerId, principal)) {
            error("Not allowed to manage staff")
        }
        return partnerStaffRepository.save(existing.copy(status = PartnerStaffStatus.ACTIVE))
    }

    suspend fun findById(id: UUID): PartnerStaff? = partnerStaffRepository.findById(id)

    suspend fun listByPartner(partnerId: UUID): List<PartnerStaff> =
        partnerStaffRepository.findByPartnerId(partnerId)

    private suspend fun ensureContactUnique(email: String, phone: String, excludeId: UUID?) {
        partnerStaffRepository.findByEmail(email)?.let {
            if (it.id != excludeId) error("Email already in use")
        }
        partnerStaffRepository.findByPhone(phone)?.let {
            if (it.id != excludeId) error("Phone already in use")
        }
    }

    private fun normalizeEmail(email: String): String = email.trim().lowercase()
    private fun normalizePhone(phone: String): String = phone.trim()

    private suspend fun generateUniqueUsername(fullName: String): String {
        val base = deriveUsername(fullName)
        var candidate = base
        var counter = 1
        while (partnerStaffRepository.findByUsername(candidate) != null) {
            candidate = "$base$counter"
            counter++
        }
        return candidate
    }

    private fun deriveUsername(fullName: String): String {
        val normalized = Normalizer.normalize(fullName.lowercase().trim(), Normalizer.Form.NFD)
            .replace(DIACRITICS_REGEX, "")
            .replace(NON_ALNUM_REGEX, " ")
            .trim()
        val parts = normalized.split("\\s+".toRegex()).filter { it.isNotBlank() }
        if (parts.isEmpty()) return "staff"
        val last = parts.last()
        val initials = parts.dropLast(1).joinToString("") { it.first().toString() }
        val base = (last + initials).ifBlank { "staff" }
        return base.take(USERNAME_MAX_LENGTH)
    }

    companion object {
        private val DIACRITICS_REGEX = "\\p{InCombiningDiacriticalMarks}+".toRegex()
        private val NON_ALNUM_REGEX = "[^a-z0-9\\s]".toRegex()
        private const val USERNAME_MAX_LENGTH = 32
    }
}
