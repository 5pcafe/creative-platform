package com.vn.fivep.creativeplatform.identify.application.security

import com.vn.fivep.creativeplatform.identify.application.models.AuthDetails
import com.vn.fivep.creativeplatform.identify.application.models.LoginResponse
import com.vn.fivep.creativeplatform.identify.application.models.PlatformPrincipal
import kotlinx.coroutines.reactive.awaitSingle
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.stereotype.Service
import org.springframework.web.server.ServerWebExchange

@Service
class LoginUseCase(
    private val authManager: AuthenticationManager,
    private val jwtService: JwtService
) {
    suspend fun login(
        channelKey: String,
        username: String,
        rawPassword: String,
        exchange: ServerWebExchange
    ): LoginResponse {
        val authToken = UsernamePasswordAuthenticationToken(username, rawPassword).apply {
            details = AuthDetails(
                exchange = exchange,
                channelKey = channelKey
            )
        }

        val authentication = authManager.authenticate(authToken).awaitSingle()

        val principal = authentication.principal as? PlatformPrincipal
            ?: throw IllegalStateException("Authentication must provide PlatformPrincipal")

        val accessToken = jwtService.generateAccessToken(principal, channelKey)
        val roles = principal.authorities.mapNotNull { it.authority }

        return LoginResponse(
            accessToken = accessToken,
            username = principal.username,
            roles = roles
        )
    }
}
