package com.vn.fivep.creativeplatform.backoffice.api.rest

import com.vn.fivep.creativeplatform.backoffice.api.dto.IssuedGiftBackofficeResponse
import com.vn.fivep.creativeplatform.backoffice.api.dto.RedeemIssuedGiftByCodeRequest
import com.vn.fivep.creativeplatform.backoffice.api.dto.RedeemIssuedGiftByCodeResponse
import com.vn.fivep.creativeplatform.backoffice.application.service.IssuedGiftBackofficeService
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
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
import java.util.UUID

@Tag(
    name = "Rewards Backoffice - Issued Gifts",
    description = "Backoffice APIs to manage issued gifts."
)
@RestController
@RequestMapping("/backoffice/v1/rewards/issued-gifts")
class IssuedGiftBackofficeController(
    private val issuedGiftBackofficeService: IssuedGiftBackofficeService
) {

    @Operation(
        summary = "List issued gifts",
        description = "Retrieve issued gifts with optional filters.",
        responses = [
            ApiResponse(responseCode = "200", description = "Issued gifts retrieved")
        ]
    )
    @GetMapping
    suspend fun listIssuedGifts(
        @RequestParam(required = false) userId: String?,
        @RequestParam(name = "giftId", required = false) issuedGiftId: UUID?,
        @RequestParam(required = false) code: String?,
        @RequestParam(required = false) partnerId: UUID?,
        @RequestParam(required = false) storeId: UUID?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): PagedResult<IssuedGiftBackofficeResponse> =
        issuedGiftBackofficeService.list(userId, issuedGiftId, code, partnerId, storeId, page, size)

    @Operation(
        summary = "Redeem an issued gift by code",
        requestBody = RequestBody(
            required = true,
            content = [Content(schema = Schema(implementation = RedeemIssuedGiftByCodeRequest::class))]
        ),
        responses = [
            ApiResponse(responseCode = "200", description = "Gift redeemed successfully")
        ]
    )
    @PostMapping("/redeem-by-code")
    suspend fun redeemIssuedGiftByCode(
        @SpringRequestBody request: RedeemIssuedGiftByCodeRequest
    ): RedeemIssuedGiftByCodeResponse =
        issuedGiftBackofficeService.redeemByCode(request)
}
