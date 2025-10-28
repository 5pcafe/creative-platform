package com.vn.fivep.creativeplatform.membership.api.rest

import com.vn.fivep.creativeplatform.membership.api.dto.WalletOperationRequest
import com.vn.fivep.creativeplatform.membership.api.mapper.toCommand
import com.vn.fivep.creativeplatform.membership.api.mapper.toResponse
import com.vn.fivep.creativeplatform.membership.application.service.WalletFacade
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.parameters.RequestBody
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody as SpringRequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@Tag(name = "Membership", description = "Wallet operations for earning and spending points.")
@RestController
@RequestMapping("/api/membership")
class MembershipController(
    private val walletFacade: WalletFacade
) {

    @Operation(
        summary = "Get or create wallet for user",
        description = "Returns the current wallet balances. Creates a wallet if it does not exist yet.",
        responses = [
            ApiResponse(responseCode = "200", description = "Wallet retrieved successfully")
        ]
    )
    @GetMapping("/wallet")
    suspend fun getWallet(
        @RequestParam userId: String
    ) = walletFacade.getOrCreateWallet(userId).toResponse()

    @Operation(
        summary = "Earn points",
        description = "Adds points to the user's wallet and emits a PointsEarned domain event.",
        requestBody = RequestBody(
            required = true,
            content = [Content(schema = Schema(implementation = WalletOperationRequest::class))]
        ),
        responses = [
            ApiResponse(responseCode = "200", description = "Wallet updated successfully")
        ]
    )
    @PostMapping("/wallet/earn")
    suspend fun earn(
        @SpringRequestBody request: WalletOperationRequest
    ) = walletFacade.earn(request.toCommand()).toResponse()

    @Operation(
        summary = "Spend points",
        description = "Consumes points from the wallet, publishing authorized and committed events. Used by reward issuance saga.",
        requestBody = RequestBody(
            required = true,
            content = [Content(schema = Schema(implementation = WalletOperationRequest::class))]
        ),
        responses = [
            ApiResponse(responseCode = "200", description = "Points spent successfully"),
            ApiResponse(responseCode = "400", description = "Insufficient points or invalid payload")
        ]
    )
    @PostMapping("/wallet/spend")
    suspend fun spend(
        @SpringRequestBody request: WalletOperationRequest
    ) = walletFacade.spend(request.toCommand()).toResponse()

    @Operation(
        summary = "Refund points",
        description = "Refunds previously spent points back to the wallet and emits a PointsRefunded event.",
        requestBody = RequestBody(
            required = true,
            content = [Content(schema = Schema(implementation = WalletOperationRequest::class))]
        ),
        responses = [
            ApiResponse(responseCode = "200", description = "Points refunded successfully")
        ]
    )
    @PostMapping("/wallet/refund")
    suspend fun refund(
        @SpringRequestBody request: WalletOperationRequest
    ) = walletFacade.refund(request.toCommand()).toResponse()
}
