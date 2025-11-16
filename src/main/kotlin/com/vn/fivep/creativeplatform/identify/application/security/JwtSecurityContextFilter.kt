package com.vn.fivep.creativeplatform.identify.application.security

import com.vn.fivep.creativeplatform.identify.application.models.PlatformPrincipal
import org.slf4j.LoggerFactory
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.ReactiveSecurityContextHolder
import org.springframework.security.core.context.SecurityContextImpl
import org.springframework.stereotype.Component
import org.springframework.web.server.ServerWebExchange
import org.springframework.web.server.WebFilter
import org.springframework.web.server.WebFilterChain
import reactor.core.publisher.Mono

@Component
class JwtSecurityContextFilter(
    private val jwtService: JwtService
) : WebFilter {

    override fun filter(exchange: ServerWebExchange, chain: WebFilterChain): Mono<Void> {
        val authHeader = exchange.request.headers.getFirst(HttpHeaders.AUTHORIZATION)
            ?: return chain.filter(exchange)

        if (!authHeader.startsWith("Bearer ", ignoreCase = true)) {
            return chain.filter(exchange)
        }

        val token = authHeader.removePrefix("Bearer").trim()

        return Mono.defer {
            try {
                val principal: PlatformPrincipal = jwtService.parseAccessToken(token)

                val authentication = UsernamePasswordAuthenticationToken(
                    principal,
                    token,
                    principal.authorities
                )
                val context = SecurityContextImpl(authentication)

                chain.filter(exchange)
                    .contextWrite(ReactiveSecurityContextHolder.withSecurityContext(Mono.just(context)))
            } catch (ex: Exception) {
                LOG.warn("JWT validation failed", ex)
                exchange.response.statusCode = HttpStatus.UNAUTHORIZED
                exchange.response.setComplete()
            }
        }
    }

    companion object {
        private val LOG = LoggerFactory.getLogger(JwtSecurityContextFilter::class.java)
    }
}