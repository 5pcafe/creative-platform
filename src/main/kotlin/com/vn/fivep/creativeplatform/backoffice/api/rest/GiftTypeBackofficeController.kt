package com.vn.fivep.creativeplatform.backoffice.api.rest

import com.vn.fivep.creativeplatform.backoffice.api.dto.GiftTypeBatchRequest
import com.vn.fivep.creativeplatform.backoffice.api.dto.GiftTypeRequest
import com.vn.fivep.creativeplatform.backoffice.api.dto.GiftTypeResponse
import com.vn.fivep.creativeplatform.backoffice.application.service.GiftTypeBackofficeService
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.parameters.RequestBody
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody as SpringRequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@Tag(name = "Rewards Backoffice - Gift Types", description = "Backoffice APIs for gift type management.")
@RestController
@RequestMapping("/backoffice/v1/rewards/gift-types")
class GiftTypeBackofficeController(
    private val giftTypeBackofficeService: GiftTypeBackofficeService
) {

    @Operation(
        summary = "List gift types",
        responses = [ApiResponse(responseCode = "200", description = "Gift types retrieved")]
    )
    @GetMapping
    suspend fun listGiftTypes(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): PagedResult<GiftTypeResponse> =
        giftTypeBackofficeService.list(page, size)

    @Operation(
        summary = "Create a gift type",
        requestBody = RequestBody(
            required = true,
            content = [Content(schema = Schema(implementation = GiftTypeRequest::class))]
        )
    )
    @PostMapping
    suspend fun createGiftType(
        @SpringRequestBody request: GiftTypeRequest
    ): GiftTypeResponse =
        giftTypeBackofficeService.create(request)

    @Operation(
        summary = "Create multiple gift types",
        requestBody = RequestBody(
            required = true,
            content = [Content(schema = Schema(implementation = GiftTypeBatchRequest::class))]
        )
    )
    @PostMapping("/batch")
    suspend fun createGiftTypes(
        @SpringRequestBody request: GiftTypeBatchRequest
    ): List<GiftTypeResponse> =
        giftTypeBackofficeService.createBatch(request.items)

    @Operation(
        summary = "Update a gift type",
        requestBody = RequestBody(
            required = true,
            content = [Content(schema = Schema(implementation = GiftTypeRequest::class))]
        )
    )
    @PutMapping("/{id}")
    suspend fun updateGiftType(
        @PathVariable id: UUID,
        @SpringRequestBody request: GiftTypeRequest
    ): GiftTypeResponse =
        giftTypeBackofficeService.update(id, request)
}
