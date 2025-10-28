package com.vn.fivep.creativeplatform.backoffice.api.rest

import com.vn.fivep.creativeplatform.backoffice.api.dto.CampaignBatchRequest
import com.vn.fivep.creativeplatform.backoffice.api.dto.CampaignRequest
import com.vn.fivep.creativeplatform.backoffice.api.dto.CampaignResponse
import com.vn.fivep.creativeplatform.backoffice.application.service.CampaignBackofficeService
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

@Tag(name = "Rewards Backoffice - Campaigns", description = "Backoffice APIs for campaign management.")
@RestController
@RequestMapping("/backoffice/v1/rewards/campaigns")
class CampaignBackofficeController(
    private val campaignBackofficeService: CampaignBackofficeService
) {

    @Operation(
        summary = "List campaigns",
        responses = [ApiResponse(responseCode = "200", description = "Campaigns retrieved")]
    )
    @GetMapping
    suspend fun listCampaigns(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): PagedResult<CampaignResponse> =
        campaignBackofficeService.list(page, size)

    @Operation(
        summary = "Create campaign",
        requestBody = RequestBody(
            required = true,
            content = [Content(schema = Schema(implementation = CampaignRequest::class))]
        )
    )
    @PostMapping
    suspend fun createCampaign(
        @SpringRequestBody request: CampaignRequest
    ): CampaignResponse =
        campaignBackofficeService.create(request)

    @Operation(
        summary = "Create multiple campaigns",
        requestBody = RequestBody(
            required = true,
            content = [Content(schema = Schema(implementation = CampaignBatchRequest::class))]
        )
    )
    @PostMapping("/batch")
    suspend fun createCampaigns(
        @SpringRequestBody request: CampaignBatchRequest
    ): List<CampaignResponse> =
        campaignBackofficeService.createBatch(request.items)

    @Operation(
        summary = "Update campaign",
        requestBody = RequestBody(
            required = true,
            content = [Content(schema = Schema(implementation = CampaignRequest::class))]
        )
    )
    @PutMapping("/{id}")
    suspend fun updateCampaign(
        @PathVariable id: UUID,
        @SpringRequestBody request: CampaignRequest
    ): CampaignResponse =
        campaignBackofficeService.update(id, request)

    @Operation(summary = "Activate campaign")
    @PostMapping("/{id}/activate")
    suspend fun activateCampaign(
        @PathVariable id: UUID
    ): CampaignResponse =
        campaignBackofficeService.activate(id)

    @Operation(summary = "End campaign")
    @PostMapping("/{id}/end")
    suspend fun endCampaign(
        @PathVariable id: UUID
    ): CampaignResponse =
        campaignBackofficeService.end(id)
}
