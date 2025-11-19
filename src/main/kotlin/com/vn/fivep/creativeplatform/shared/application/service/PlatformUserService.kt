package com.vn.fivep.creativeplatform.shared.application.service

import com.vn.fivep.creativeplatform.shared.application.model.PlatFormUserQuery
import com.vn.fivep.creativeplatform.shared.application.model.PlatformUser
import com.vn.fivep.creativeplatform.shared.application.model.UserCounter
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.awaitBody

@Service
class PlatformUserService(
    @Value("\${client.user.host}") private val host: String,
    @Value("\${client.user.path}") private val path: String,
) {
    private val webClient = WebClient.builder()
        .baseUrl("$host$path")
        .defaultHeader(
        HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE
        )
        .build()

    suspend fun listUser(
        query: PlatFormUserQuery
    ): List<PlatformUser> = webClient.post()
        .uri("/list")
        .bodyValue(query)
        .retrieve()
        .awaitBody()

    suspend fun getUser(userId: String): PlatformUser? =
        webClient.get()
            .uri("/get/{userId}", userId)
            .retrieve()
            .awaitBody()


    suspend fun createUser(user: PlatformUser): PlatformUser =
        webClient.post()
            .uri("/create")
            .bodyValue(user)
            .retrieve()
            .awaitBody()

    suspend fun countUser(): UserCounter =
        webClient.get()
            .uri("/count")
            .retrieve()
            .awaitBody()
}