package com.vn.fivep.creativeplatform.identify.application.security

import com.vn.fivep.creativeplatform.identify.application.models.AuthDetails
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.authentication.ReactiveAuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import reactor.core.publisher.Mono

@Service
class AuthenticationManager(
    private val providers: Map<String, @JvmSuppressWildcards AuthProviderBase>,
    private val passwordEncoder: PasswordEncoder
) : ReactiveAuthenticationManager {

    override fun authenticate(authentication: Authentication): Mono<Authentication> {
        val channelDetails = (authentication.details as? AuthDetails)
            ?: return Mono.error(BadCredentialsException("AuthDetails missing"))

        val rawPassword = authentication.credentials as? String
            ?: return Mono.error(BadCredentialsException("Credentials missing"))

        val provider = providers[channelDetails.channelKey]
            ?: return Mono.error(BadCredentialsException("Unknown channel ${channelDetails.channelKey}"))

        val username = authentication.name

        return provider.findByUsername(username)
            .switchIfEmpty(Mono.error(BadCredentialsException("Invalid credentials")))
            .flatMap { userDetails ->
                if (!passwordEncoder.matches(rawPassword, userDetails.password)) {
                    return@flatMap Mono.error<Authentication>(BadCredentialsException("Invalid credentials"))
                }

                val authenticated = UsernamePasswordAuthenticationToken(
                    userDetails,
                    userDetails.password,
                    userDetails.authorities
                ).apply { details = channelDetails }

                Mono.just(authenticated)
            }
    }
}
