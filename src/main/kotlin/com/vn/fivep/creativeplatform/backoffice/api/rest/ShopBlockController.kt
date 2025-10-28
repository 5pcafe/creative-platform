package com.vn.fivep.creativeplatform.backoffice.api.rest

import com.vn.fivep.creativeplatform.backoffice.api.dto.CreateShopBlockRequest
import com.vn.fivep.creativeplatform.backoffice.api.dto.UpdateShopBlockOrderRequest
import com.vn.fivep.creativeplatform.backoffice.application.service.ShopBlockBackofficeService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.parameters.RequestBody
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody as SpringRequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@Tag(name = "Shop Backoffice", description = "Backoffice management APIs for shop blocks.")
@RestController
@RequestMapping("/backoffice/v1/shop")
class ShopBlockController(
    private val shopBlockBackofficeService: ShopBlockBackofficeService
) {

    @Operation(
        summary = "Create a new shop block",
        requestBody = RequestBody(
            required = true,
            content = [Content(schema = Schema(implementation = CreateShopBlockRequest::class))]
        ),
        responses = [
            ApiResponse(responseCode = "200", description = "Block created successfully")
        ]
    )
    @PostMapping("/blocks")
    suspend fun createBlock(
        @SpringRequestBody request: CreateShopBlockRequest
    ) = shopBlockBackofficeService.createBlock(request)

    @Operation(
        summary = "Reorder shop blocks",
        requestBody = RequestBody(
            required = true,
            content = [Content(schema = Schema(implementation = UpdateShopBlockOrderRequest::class))]
        ),
        responses = [
            ApiResponse(responseCode = "200", description = "Block priorities updated")
        ]
    )
    @PutMapping("/blocks/order")
    suspend fun reorderBlocks(
        @SpringRequestBody request: UpdateShopBlockOrderRequest
    ) {
        shopBlockBackofficeService.reorderBlocks(request)
    }
}
