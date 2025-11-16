package com.vn.fivep.creativeplatform.identify.application.models

import com.vn.fivep.creativeplatform.identify.domain.model.AccountType
import com.vn.fivep.creativeplatform.identify.domain.model.GlobalRole
import org.springframework.security.core.userdetails.UserDetails

interface PlatformPrincipal : UserDetails {
    val accountId: String
    val accountType: AccountType
    val globalRoles: List<GlobalRole>
    fun additionalClaims(): Map<String, Any?> = emptyMap()
}