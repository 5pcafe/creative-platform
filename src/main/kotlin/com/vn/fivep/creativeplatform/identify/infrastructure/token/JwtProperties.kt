package com.vn.fivep.creativeplatform.identify.infrastructure.token

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties("identify.security.jwt")
data class JwtProperties(
    val secret: String,
    val issuer: String,
    val accessTokenTtlSeconds: Long
)
