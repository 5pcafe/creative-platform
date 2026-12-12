package com.vn.fivep.creativeplatform.identify.application.security

import org.slf4j.LoggerFactory
import org.springframework.http.HttpHeaders
import org.springframework.stereotype.Service
import org.springframework.web.server.ServerWebExchange

@Service
class LogoutUseCase(
    private val jwtService: JwtService
) {

    private val logger = LoggerFactory.getLogger(javaClass)

    suspend fun logout(exchange: ServerWebExchange) {
        val token = exchange.request.headers.getFirst(HttpHeaders.AUTHORIZATION)
            ?.takeIf { it.startsWith("Bearer ", ignoreCase = true) }
            ?.removePrefix("Bearer ")
            ?.trim()

        if (token.isNullOrBlank()) {
            logger.debug("Logout requested without bearer token")
            return
        }

        runCatching { jwtService.parseAccessToken(token) }
            .onFailure { logger.debug("Failed to parse access token during logout: {}", it.message) }
    }
}
