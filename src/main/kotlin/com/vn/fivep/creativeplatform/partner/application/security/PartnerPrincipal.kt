package com.vn.fivep.creativeplatform.partner.application.security

import com.vn.fivep.creativeplatform.identify.application.models.PlatformPrincipal
import com.vn.fivep.creativeplatform.identify.domain.model.AccountType
import com.vn.fivep.creativeplatform.identify.domain.model.GlobalRole
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerStaffRole
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.userdetails.UserDetails
import java.util.UUID

data class PartnerPrincipal(
    private val delegate: UserDetails,
    val partnerId: UUID,
    val staffId: UUID,
    val storeIds: Set<UUID>,
    val staffRole: PartnerStaffRole,
    override val globalRoles: List<GlobalRole>
) : PlatformPrincipal {

    override val accountId: String = staffId.toString()
    override val accountType: AccountType = AccountType.PARTNER

    override fun getAuthorities(): Collection<GrantedAuthority> = delegate.authorities

    override fun getPassword(): String? = delegate.password

    override fun getUsername(): String = delegate.username

    override fun isAccountNonExpired(): Boolean = delegate.isAccountNonExpired

    override fun isAccountNonLocked(): Boolean = delegate.isAccountNonLocked

    override fun isCredentialsNonExpired(): Boolean = delegate.isCredentialsNonExpired

    override fun isEnabled(): Boolean = delegate.isEnabled

    override fun additionalClaims(): Map<String, Any?> = mapOf(
        "partnerId" to partnerId.toString(),
        "staffId" to staffId.toString(),
        "storeIds" to storeIds.map(UUID::toString),
        "partnerRole" to staffRole.name
    )
}
