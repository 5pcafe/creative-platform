package com.vn.fivep.creativeplatform.shared.application.security

import com.nimbusds.jwt.JWTClaimsSet
import com.vn.fivep.creativeplatform.backoffice.application.security.BackofficePrincipal
import com.vn.fivep.creativeplatform.backoffice.domain.model.BackofficeRole
import com.vn.fivep.creativeplatform.identify.application.models.PlatformPrincipal
import com.vn.fivep.creativeplatform.identify.domain.model.AccountType
import com.vn.fivep.creativeplatform.identify.domain.model.GlobalRole
import com.vn.fivep.creativeplatform.partner.application.security.PartnerPrincipal
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerStaffRole
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.slf4j.LoggerFactory
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.ReactiveSecurityContextHolder
import org.springframework.security.core.userdetails.User
import java.util.UUID

object PlatformSecurity {

    private val LOG = LoggerFactory.getLogger(PlatformSecurity::class.java)

    suspend fun currentPrincipal(): PlatformPrincipal {
        try {
            val context = ReactiveSecurityContextHolder.getContext().awaitSingleOrNull()
                ?: throw IllegalStateException("No SecurityContext in ReactiveSecurityContextHolder")

            val authentication = context.authentication
                ?: throw IllegalStateException("No authentication in SecurityContext")

            val principal = authentication.principal
            return principal as? PlatformPrincipal
                ?: throw IllegalStateException(
                    "Principal is not PlatformPrincipal: ${principal?.javaClass?.name}"
                )
        } catch (e: Exception) {
            LOG.error("Failed to get current principal", e)
            throw e
        }
    }

    suspend inline fun <reified T : PlatformPrincipal> currentPrincipalAs(): T {
        val principal = currentPrincipal()
        return principal as? T
            ?: throw IllegalStateException("Principal is not ${T::class.simpleName}")
    }

    fun principalFromClaims(claimsSet: JWTClaimsSet): PlatformPrincipal {
        val accountId = claimsSet.subject
            ?: throw IllegalArgumentException("Missing account id")
        val username = claimsSet.getStringClaim("username")
        val accountType = claimsSet.getStringClaim("accountType")
            ?.let { AccountType.valueOf(it) }
            ?: throw IllegalArgumentException("Missing account type")

        val globalRoles = claimsSet.getStringListClaim("globalRoles")
            ?.mapNotNull { runCatching { GlobalRole.valueOf(it) }.getOrNull() }
            ?: emptyList()

        val authorities = authoritiesFromRoles(globalRoles)

        return when (accountType) {
            AccountType.PARTNER ->
                buildPartnerPrincipal(claimsSet, accountId, username, globalRoles, authorities)
            AccountType.BACKOFFICE ->
                buildBackofficePrincipal(claimsSet, accountId, username, globalRoles, authorities)
            else -> GenericPlatformPrincipal(
                usernameValue = username,
                accountId = accountId,
                accountType = accountType,
                globalRoles = globalRoles,
                authoritiesValue = authorities
            )
        }
    }

    private fun authoritiesFromRoles(globalRoles: List<GlobalRole>): List<GrantedAuthority> =
        globalRoles.map { SimpleGrantedAuthority("ROLE_${it.name}") }

    private fun buildPartnerPrincipal(
        claimsSet: JWTClaimsSet,
        accountId: String,
        username: String?,
        globalRoles: List<GlobalRole>,
        authorities: Collection<GrantedAuthority>
    ): PartnerPrincipal {
        val partnerId = claimsSet.getStringClaim("partnerId")
            ?.let(UUID::fromString)
            ?: throw IllegalArgumentException("Missing partnerId claim for partner account")

        val staffId = claimsSet.getStringClaim("staffId")
            ?.let(UUID::fromString)
            ?: throw IllegalArgumentException("Missing staffId claim for partner account")

        val storeIds = claimsSet.getStringListClaim("storeIds")
            ?.mapNotNull { runCatching { UUID.fromString(it) }.getOrNull() }
            ?.toSet()
            ?: emptySet()

        val staffRole = claimsSet.getStringClaim("partnerRole")
            ?.let { PartnerStaffRole.valueOf(it) }
            ?: throw IllegalArgumentException("Missing partnerRole claim for partner account")

        val user = User
            .withUsername(username ?: accountId)
            .password("")
            .authorities(authorities)
            .accountExpired(false)
            .accountLocked(false)
            .credentialsExpired(false)
            .disabled(false)
            .build()

        return PartnerPrincipal(
            delegate = user,
            partnerId = partnerId,
            staffId = staffId,
            storeIds = storeIds,
            staffRole = staffRole,
            globalRoles = globalRoles
        )
    }

    private fun buildBackofficePrincipal(
        claimsSet: JWTClaimsSet,
        accountId: String,
        username: String?,
        globalRoles: List<GlobalRole>,
        authorities: Collection<GrantedAuthority>
    ): BackofficePrincipal {
        val role = claimsSet.getStringClaim("backofficeRole")
            ?.let { BackofficeRole.valueOf(it) }
            ?: throw IllegalArgumentException("Missing backofficeRole claim for backoffice account")

        val fullName = claimsSet.getStringClaim("fullName") ?: ""
        val email = claimsSet.getStringClaim("email") ?: ""
        val accountUuid = runCatching { UUID.fromString(accountId) }
            .getOrElse { throw IllegalArgumentException("Invalid backoffice account id: $accountId", it) }

        val user = User
            .withUsername(username ?: accountId)
            .password("")
            .authorities(authorities)
            .accountExpired(false)
            .accountLocked(false)
            .credentialsExpired(false)
            .disabled(false)
            .build()

        return BackofficePrincipal(
            delegate = user,
            id = accountUuid,
            fullName = fullName,
            email = email,
            role = role,
            globalRoles = globalRoles
        )
    }
}

data class GenericPlatformPrincipal(
    private val usernameValue: String?,
    override val accountId: String,
    override val accountType: AccountType,
    override val globalRoles: List<GlobalRole>,
    private val authoritiesValue: Collection<GrantedAuthority>
) : PlatformPrincipal {
    override fun getAuthorities(): Collection<GrantedAuthority> = authoritiesValue
    override fun getPassword(): String? = null
    override fun getUsername(): String = usernameValue ?: accountId
    override fun isAccountNonExpired(): Boolean = true
    override fun isAccountNonLocked(): Boolean = true
    override fun isCredentialsNonExpired(): Boolean = true
    override fun isEnabled(): Boolean = true
    override fun additionalClaims(): Map<String, Any?> = emptyMap()
}
