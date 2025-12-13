package com.vn.fivep.creativeplatform.identify.infrastructure.configuration

import com.vn.fivep.creativeplatform.identify.infrastructure.token.JwtProperties
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import com.vn.fivep.creativeplatform.identify.application.security.JwtSecurityContextFilter
import org.springframework.http.HttpMethod
import org.springframework.security.authentication.ReactiveAuthenticationManager
import org.springframework.security.config.annotation.method.configuration.EnableReactiveMethodSecurity
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity
import org.springframework.security.config.web.server.SecurityWebFiltersOrder
import org.springframework.security.config.web.server.ServerHttpSecurity
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.server.SecurityWebFilterChain
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.reactive.CorsConfigurationSource
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource


@Configuration
@EnableWebFluxSecurity
@EnableReactiveMethodSecurity
@EnableConfigurationProperties(JwtProperties::class)
class SecurityConfiguration(
    @Value("\${spring.webflux.base-path:}") private val webfluxBasePath: String
) {

    @Bean
    fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()

    @Bean
    fun corsConfigurationSource(): CorsConfigurationSource {
        val config = CorsConfiguration().apply {
            allowedOrigins = listOf(
                "https://cafechatxam.com",
                "https://staff.cafechatxam.com",
                "https://partner.cafechatxam.com",
                "http://localhost:3000",
                "http://localhost:8080",
            )

            allowCredentials = true

            allowedMethods = listOf("*")
            allowedHeaders = listOf("*")
            exposedHeaders = listOf("*")

            maxAge = 3600
        }

        return UrlBasedCorsConfigurationSource().apply {
            registerCorsConfiguration("/**", config)
        }
    }

    @Bean
    fun securityWebFilterChain(
        http: ServerHttpSecurity,
        authenticationManager: ReactiveAuthenticationManager,
        jwtSecurityContextFilter: JwtSecurityContextFilter
    ): SecurityWebFilterChain =
        http
            .cors { cors -> cors.configurationSource(corsConfigurationSource()) }
            .csrf { it.disable() }
            .httpBasic { it.disable() }
            .formLogin { it.disable() }
            .authenticationManager(authenticationManager)
            .addFilterAt(jwtSecurityContextFilter, SecurityWebFiltersOrder.AUTHENTICATION)
            .authorizeExchange { exchanges ->
                exchanges
                    .pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                    .pathMatchers(
                        *expand(
                            "/auth/**",
                            "/docs/**",
                            "/swagger-ui.html",
                            "/swagger-ui/**",
                            "/v3/api-docs/**",
                            "/actuator/**",
                        )
                    ).permitAll()
                    .pathMatchers(*expand("/backoffice/v1/accounts/**"))
                    .hasRole("BACKOFFICE_ADMIN")
                    .pathMatchers(*expand("/backoffice/v1/**"))
                    .hasAnyRole("BACKOFFICE_ADMIN", "BACKOFFICE_FINANCE", "BACKOFFICE_MARKETING")
                    .pathMatchers(*expand("/partner/v1/**"))
                    .hasAnyRole("PARTNER_OWNER", "PARTNER_ADMIN", "PARTNER_STAFF")
                    .anyExchange().permitAll()
            }
            .build()

    private fun expand(vararg patterns: String): Array<String> {
        if (patterns.isEmpty()) return emptyArray()
        val base = webfluxBasePath.trimEnd('/')
        return patterns.flatMap { pattern ->
            if (base.isBlank()) {
                listOf(pattern)
            } else {
                listOf(pattern, "$base$pattern")
            }
        }.distinct().toTypedArray()
    }
}
