package com.vn.fivep.creativeplatform.backoffice.api.rest

import com.vn.fivep.creativeplatform.backoffice.api.dto.CreateShopBlockRequest
import com.vn.fivep.creativeplatform.backoffice.api.dto.UpdateShopBlockOrderRequest
import com.vn.fivep.creativeplatform.backoffice.api.dto.ShopBlockResponse
import com.vn.fivep.creativeplatform.backoffice.api.dto.UpdateShopBlockRequest
import com.vn.fivep.creativeplatform.backoffice.api.dto.UpdateShopBlockStatusRequest
import com.vn.fivep.creativeplatform.backoffice.application.service.ShopBlockBackofficeService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.parameters.RequestBody
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody as SpringRequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import java.util.UUID

@Tag(name = "Shop Backoffice", description = "Backoffice management APIs for shop blocks.")
@RestController
@RequestMapping("/backoffice/v1/shop")
class ShopBlockController(
    private val shopBlockBackofficeService: ShopBlockBackofficeService
) {

    @Operation(
        summary = "List shop blocks",
        responses = [
            ApiResponse(responseCode = "200", description = "Blocks fetched successfully")
        ]
    )
    @GetMapping("/blocks")
    suspend fun listBlocks(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): PagedResult<ShopBlockResponse> = shopBlockBackofficeService.listBlocks(page, size)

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

    @Operation(
        summary = "Update shop block",
        requestBody = RequestBody(
            required = true,
            content = [Content(schema = Schema(implementation = UpdateShopBlockRequest::class))]
        ),
        responses = [
            ApiResponse(responseCode = "200", description = "Block updated successfully"),
            ApiResponse(responseCode = "404", description = "Block not found")
        ]
    )
    @PutMapping("/blocks/{blockId}")
    suspend fun updateBlock(
        @PathVariable blockId: UUID,
        @SpringRequestBody request: UpdateShopBlockRequest
    ): ShopBlockResponse =
        shopBlockBackofficeService.updateBlock(blockId, request)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Block not found")

    @Operation(
        summary = "Update shop block status",
        requestBody = RequestBody(
            required = true,
            content = [Content(schema = Schema(implementation = UpdateShopBlockStatusRequest::class))]
        ),
        responses = [
            ApiResponse(responseCode = "200", description = "Block status updated"),
            ApiResponse(responseCode = "404", description = "Block not found")
        ]
    )
    @PutMapping("/blocks/{blockId}/status")
    suspend fun updateBlockStatus(
        @PathVariable blockId: UUID,
        @SpringRequestBody request: UpdateShopBlockStatusRequest
    ): ShopBlockResponse =
        shopBlockBackofficeService.updateBlockStatus(blockId, request.status)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Block not found")
}
