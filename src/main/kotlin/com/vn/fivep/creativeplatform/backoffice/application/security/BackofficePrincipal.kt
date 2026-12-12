package com.vn.fivep.creativeplatform.backoffice.application.security

import com.vn.fivep.creativeplatform.backoffice.domain.model.BackofficeRole
import com.vn.fivep.creativeplatform.identify.application.models.PlatformPrincipal
import com.vn.fivep.creativeplatform.identify.domain.model.AccountType
import com.vn.fivep.creativeplatform.identify.domain.model.GlobalRole
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.userdetails.UserDetails
import java.util.UUID

data class BackofficePrincipal(
    private val delegate: UserDetails,
    val id: UUID,
    val fullName: String,
    val email: String,
    val role: BackofficeRole,
    override val globalRoles: List<GlobalRole>
) : PlatformPrincipal {

    override val accountId: String = id.toString()
    override val accountType: AccountType = AccountType.BACKOFFICE

    override fun getAuthorities(): Collection<GrantedAuthority> = delegate.authorities
    override fun getPassword(): String? = delegate.password
    override fun getUsername(): String = delegate.username
    override fun isAccountNonExpired(): Boolean = delegate.isAccountNonExpired
    override fun isAccountNonLocked(): Boolean = delegate.isAccountNonLocked
    override fun isCredentialsNonExpired(): Boolean = delegate.isCredentialsNonExpired
    override fun isEnabled(): Boolean = delegate.isEnabled

    override fun additionalClaims(): Map<String, Any?> = mapOf(
        "backofficeRole" to role.name,
        "fullName" to fullName,
        "email" to email
    )
}
