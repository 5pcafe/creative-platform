package com.vn.fivep.creativeplatform.identify.infrastructure.web

import com.vn.fivep.creativeplatform.identify.application.models.LoginRequest
import com.vn.fivep.creativeplatform.identify.application.models.LoginResponse
import com.vn.fivep.creativeplatform.identify.application.security.LoginUseCase
import com.vn.fivep.creativeplatform.identify.application.security.LogoutUseCase
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ServerWebExchange

@RestController
@RequestMapping("/auth")
class AuthController(
    private val loginUseCase: LoginUseCase,
    private val logoutUseCase: LogoutUseCase
) {

    @PostMapping("/login")
    suspend fun login(
        @RequestHeader("X-Client-Channel") clientChannel: String,
        @RequestBody request: LoginRequest,
        exchange: ServerWebExchange
    ): LoginResponse = loginUseCase.login(
        channelKey = clientChannel,
        username = request.username,
        rawPassword = request.password,
        exchange = exchange
    )

    @PostMapping("/logout")
    suspend fun logout(exchange: ServerWebExchange) {
        logoutUseCase.logout(exchange)
    }
}
