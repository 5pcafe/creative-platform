package com.vn.fivep.creativeplatform.identify.application.security

import org.springframework.security.core.userdetails.UserDetails
import reactor.core.publisher.Mono

interface AuthProviderBase {
    fun findByUsername(username: String): Mono<UserDetails>
}
