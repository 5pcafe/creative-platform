package com.vn.fivep.creativeplatform.backoffice.api.rest

import com.vn.fivep.creativeplatform.backoffice.api.dto.BackofficeAccountResponse
import com.vn.fivep.creativeplatform.backoffice.api.dto.CreateBackofficeAccountRequest
import com.vn.fivep.creativeplatform.backoffice.api.dto.UpdateBackofficeAccountRequest
import com.vn.fivep.creativeplatform.backoffice.api.dto.toResponse
import com.vn.fivep.creativeplatform.backoffice.application.service.BackofficeAccountService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import java.util.UUID

@RestController
@RequestMapping("/backoffice/v1/accounts")
class BackofficeAccountController(
    private val backofficeAccountService: BackofficeAccountService
) {

    @GetMapping
    suspend fun listAccounts(): List<BackofficeAccountResponse> =
        backofficeAccountService.listAccounts().map { it.toResponse() }

    @GetMapping("/{id}")
    suspend fun getAccount(@PathVariable id: UUID): BackofficeAccountResponse =
        backofficeAccountService.getAccount(id)?.toResponse()
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found")

    @PostMapping
    suspend fun createAccount(
        @RequestBody request: CreateBackofficeAccountRequest
    ): BackofficeAccountResponse =
        backofficeAccountService.createAccount(request.toCommand()).toResponse()

    @PutMapping("/{id}")
    suspend fun updateAccount(
        @PathVariable id: UUID,
        @RequestBody request: UpdateBackofficeAccountRequest
    ): BackofficeAccountResponse =
        backofficeAccountService.updateAccount(id, request.toCommand()).toResponse()
}
