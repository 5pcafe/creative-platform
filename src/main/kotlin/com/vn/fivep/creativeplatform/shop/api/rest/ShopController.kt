package com.vn.fivep.creativeplatform.shop.api.rest

import com.vn.fivep.creativeplatform.shop.api.dto.ShopBlockDetailResponse
import com.vn.fivep.creativeplatform.shop.api.dto.ShopBlockWithItemsResponse
import com.vn.fivep.creativeplatform.shop.api.mapper.toResponse
import com.vn.fivep.creativeplatform.shop.application.service.ShopQueryService
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@Tag(name = "Shop", description = "Client APIs for retrieving shop blocks.")
@RestController
@RequestMapping("/api/shop")
class ShopController(
    private val shopQueryService: ShopQueryService
) {

    @Operation(
        summary = "List blocks of a shop",
        responses = [
            ApiResponse(responseCode = "200", description = "Blocks retrieved successfully"),
            ApiResponse(responseCode = "400", description = "Invalid request")
        ]
    )
    @GetMapping("/blocks")
    suspend fun listBlocks(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): PagedResult<ShopBlockWithItemsResponse> {
        val paged = shopQueryService.getBlocks(page, size, previewSize = 50)
        return PagedResult(
            items = paged.items.map { it.toResponse() },
            total = paged.total,
            page = paged.page,
            size = paged.size,
        )
    }

    @Operation(
        summary = "Get block detail",
        responses = [
            ApiResponse(responseCode = "200", description = "Block retrieved successfully"),
            ApiResponse(responseCode = "404", description = "Block not found")
        ]
    )
    @GetMapping("/blocks/{blockId}")
    suspend fun getBlock(
        @PathVariable blockId: UUID,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): ShopBlockDetailResponse =
        shopQueryService.getBlockDetail(blockId, page, size).toResponse()
}
