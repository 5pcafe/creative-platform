package com.vn.fivep.creativeplatform.identify.application.models

import org.springframework.web.server.ServerWebExchange

data class LoginRequest(
    val username: String,
    val password: String
)

data class LoginResponse(
    val accessToken: String,
    val username: String,
    val roles: List<String>
)

data class AuthDetails(
    val exchange: ServerWebExchange,
    val channelKey: String
)