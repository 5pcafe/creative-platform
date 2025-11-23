package com.vn.fivep.creativeplatform.partner.application.security

import com.vn.fivep.creativeplatform.identify.application.security.AuthProviderBase
import com.vn.fivep.creativeplatform.identify.domain.model.GlobalRole
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerStaff
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerStaffRole
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerStaffStatus
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerStaffRepository
import kotlinx.coroutines.runBlocking
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Service
import reactor.core.publisher.Mono

@Service("partner")
class PartnerAuthProviderImpl(
    private val partnerStaffRepository: PartnerStaffRepository
) : AuthProviderBase {

    override fun findByUsername(username: String): Mono<UserDetails> =
        Mono.fromCallable {
            runBlocking { findStaffByIdentifier(username) }
        }.flatMap { staff ->
            if (staff == null) {
                Mono.empty()
            } else {
                Mono.just(toPrincipal(staff))
            }
        }

    private suspend fun findStaffByIdentifier(identifier: String): PartnerStaff? {
        val normalizedEmail = identifier.trim().lowercase()
        val normalizedPhone = identifier.trim()
        return partnerStaffRepository.findByUsername(identifier)
            ?: partnerStaffRepository.findByEmail(normalizedEmail)
            ?: partnerStaffRepository.findByPhone(normalizedPhone)
    }

    private fun toPrincipal(staff: PartnerStaff): PartnerPrincipal {
        require(staff.status == PartnerStaffStatus.ACTIVE) { "Staff is not active" }
        val staffId = staff.id ?: error("Partner staff missing id")

        val authorities = buildList {
            add(SimpleGrantedAuthority("ROLE_PARTNER_${staff.role.name}"))
            storeAuthorities(staff.role).forEach { add(SimpleGrantedAuthority(it)) }
        }

        val user = User(staff.username, staff.passwordHash, authorities)
        return PartnerPrincipal(
            delegate = user,
            partnerId = staff.partnerId,
            staffId = staffId,
            storeIds = staff.storeIds,
            staffRole = staff.role,
            globalRoles = mapGlobalRoles(staff.role)
        )
    }

    private fun storeAuthorities(role: PartnerStaffRole): List<String> =
        when (role) {
            PartnerStaffRole.OWNER -> listOf("ROLE_OWNER", "ROLE_MANAGER", "ROLE_CASHIER")
            PartnerStaffRole.MANAGER -> listOf("ROLE_MANAGER", "ROLE_CASHIER")
            PartnerStaffRole.CASHIER -> listOf("ROLE_CASHIER")
            PartnerStaffRole.VIEWER -> emptyList()
        }

    private fun mapGlobalRoles(role: PartnerStaffRole): List<GlobalRole> =
        when (role) {
            PartnerStaffRole.OWNER -> listOf(GlobalRole.PARTNER_OWNER)
            PartnerStaffRole.MANAGER -> listOf(GlobalRole.PARTNER_ADMIN)
            else -> listOf(GlobalRole.PARTNER_STAFF)
        }
}
