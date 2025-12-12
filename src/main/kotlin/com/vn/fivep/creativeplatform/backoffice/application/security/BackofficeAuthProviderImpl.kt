package com.vn.fivep.creativeplatform.backoffice.application.security

import com.vn.fivep.creativeplatform.backoffice.domain.model.BackofficeAccountStatus
import com.vn.fivep.creativeplatform.backoffice.domain.model.BackofficeRole
import com.vn.fivep.creativeplatform.backoffice.domain.repository.BackofficeAccountRepository
import com.vn.fivep.creativeplatform.identify.application.security.AuthProviderBase
import com.vn.fivep.creativeplatform.identify.domain.model.GlobalRole
import kotlinx.coroutines.runBlocking
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Service
import reactor.core.publisher.Mono

@Service("backoffice")
class dBackofficeAuthProviderImpl(
    private val accountRepository: BackofficeAccountRepository
) : AuthProviderBase {

    override fun findByUsername(username: String): Mono<UserDetails> =
        Mono.fromCallable {
            runBlocking {
                val normalizedUsername = username.trim()
                accountRepository.findByUsername(normalizedUsername)
                    ?: accountRepository.findByEmail(normalizedUsername.lowercase())
            }
        }.flatMap { account ->
            when {
                account == null -> Mono.empty()
                account.status != BackofficeAccountStatus.ACTIVE ->
                    Mono.error(BadCredentialsException("Invalid credentials"))
                else -> {
                    val authorities = mapAuthorities(account.role)
                    val user = User(account.username, account.passwordHash, authorities)
                    val principal = BackofficePrincipal(
                        delegate = user,
                        id = account.id ?: error("Backoffice account missing id"),
                        fullName = account.fullName,
                        email = account.email,
                        role = account.role,
                        globalRoles = mapGlobalRoles(account.role)
                    )
                    Mono.just(principal)
                }
            }
        }

    private fun mapAuthorities(role: BackofficeRole): List<SimpleGrantedAuthority> =
        mapGlobalRoles(role).map { SimpleGrantedAuthority("ROLE_${it.name}") }

    private fun mapGlobalRoles(role: BackofficeRole): List<GlobalRole> =
        when (role) {
            BackofficeRole.ADMIN -> listOf(GlobalRole.BACKOFFICE_ADMIN)
            BackofficeRole.FINANCE -> listOf(GlobalRole.BACKOFFICE_FINANCE)
            BackofficeRole.MARKETING -> listOf(GlobalRole.BACKOFFICE_MARKETING)
        }
}
