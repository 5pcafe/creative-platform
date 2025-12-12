package com.vn.fivep.creativeplatform.identify.domain.model

data class AuthUser(
    val accountId: String,
    val username: String,
    val password: String,
    val enabled: Boolean = true,
    val accountType: AccountType,
    val globalRoles: List<GlobalRole> = emptyList()
)

enum class AccountType {
    PARTNER,
    BACKOFFICE,
    END_USER
}

enum class GlobalRole {
    PARTNER_OWNER,
    PARTNER_ADMIN,
    PARTNER_STAFF,
    BACKOFFICE_ADMIN,
    BACKOFFICE_FINANCE,
    BACKOFFICE_MARKETING
}
