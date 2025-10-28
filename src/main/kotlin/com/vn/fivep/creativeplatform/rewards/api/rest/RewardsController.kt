package com.vn.fivep.creativeplatform.rewards.api.rest

import com.vn.fivep.creativeplatform.rewards.api.dto.IssueByPointsRequest
import com.vn.fivep.creativeplatform.rewards.api.dto.IssuedGiftResponse
import com.vn.fivep.creativeplatform.rewards.api.dto.RedeemGiftRequest
import com.vn.fivep.creativeplatform.rewards.api.dto.RedemptionResponse
import com.vn.fivep.creativeplatform.rewards.api.mapper.toCommand
import com.vn.fivep.creativeplatform.rewards.api.mapper.toResponse
import com.vn.fivep.creativeplatform.rewards.application.service.IssueByPointsSagaService
import com.vn.fivep.creativeplatform.rewards.application.service.RewardsService
import com.vn.fivep.creativeplatform.rewards.domain.model.IssuedGiftState
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.parameters.RequestBody
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody as SpringRequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@Tag(name = "Rewards", description = "Client APIs to view and consume rewards.")
@RestController
@RequestMapping("/api/rewards")
class RewardsController(
    private val rewardsService: RewardsService,
    private val issueByPointsSagaService: IssueByPointsSagaService
) {

    @Operation(
        summary = "List user gifts",
        description = "Retrieve issued gifts for a user filtered by state.",
        responses = [
            ApiResponse(responseCode = "200", description = "Gifts retrieved successfully")
        ]
    )
    @GetMapping("/wallet")
    suspend fun listUserGifts(
        @RequestParam userId: String,
        @RequestParam(required = false) state: IssuedGiftState?
    ): List<IssuedGiftResponse> =
        rewardsService.listUserGifts(userId, state).map { it.toResponse() }

    @Operation(
        summary = "Issue gift by points",
        description = "Redeems membership points to issue a campaign gift asynchronously with the membership wallet.",
        requestBody = RequestBody(
            required = true,
            content = [Content(schema = Schema(implementation = IssueByPointsRequest::class))]
        ),
        responses = [
            ApiResponse(responseCode = "200", description = "Gift issued successfully"),
            ApiResponse(responseCode = "400", description = "Validation failed or insufficient points")
        ]
    )
    @PostMapping("/campaigns/{campaignId}/issue-by-points")
    suspend fun issueByPoints(
        @PathVariable campaignId: UUID,
        @SpringRequestBody request: IssueByPointsRequest
    ): IssuedGiftResponse =
        issueByPointsSagaService.issueByPoints(request.toCommand(campaignId)).toResponse()

    @Operation(
        summary = "Activate an issued gift",
        description = "Marks a gift as activated and ready for redemption.",
        responses = [
            ApiResponse(responseCode = "200", description = "Gift activated successfully")
        ]
    )
    @PostMapping("/issued/{issuedId}/activate")
    suspend fun activateGift(
        @PathVariable issuedId: UUID
    ): IssuedGiftResponse =
        rewardsService.activateGift(issuedId).toResponse()

    @Operation(
        summary = "Redeem a gift",
        description = "Marks a gift as redeemed and records redemption metadata.",
        requestBody = RequestBody(
            required = true,
            content = [Content(schema = Schema(implementation = RedeemGiftRequest::class))]
        ),
        responses = [
            ApiResponse(responseCode = "200", description = "Gift redeemed successfully")
        ]
    )
    @PostMapping("/issued/{issuedId}/redeem")
    suspend fun redeemGift(
        @PathVariable issuedId: UUID,
        @SpringRequestBody request: RedeemGiftRequest
    ): RedemptionResponse =
        rewardsService.redeemGift(request.toCommand(issuedId))
            .second
            .toResponse()
}
