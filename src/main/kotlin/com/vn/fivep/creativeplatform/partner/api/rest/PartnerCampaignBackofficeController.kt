package com.vn.fivep.creativeplatform.partner.api.rest

import com.vn.fivep.creativeplatform.partner.api.dto.CampaignApprovalRequest
import com.vn.fivep.creativeplatform.partner.api.dto.CampaignDraftResponse
import com.vn.fivep.creativeplatform.partner.api.dto.toDomainCampaign
import com.vn.fivep.creativeplatform.partner.api.dto.toDomainGift
import com.vn.fivep.creativeplatform.partner.application.service.PartnerCampaignApprovalCommand
import com.vn.fivep.creativeplatform.partner.application.service.PartnerCampaignApprovalService
import com.vn.fivep.creativeplatform.partner.application.service.PartnerCampaignService
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerCampaignDraft
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/backoffice/v1/partner-campaigns")
class PartnerCampaignBackofficeController(
    private val partnerCampaignService: PartnerCampaignService,
    private val partnerCampaignApprovalService: PartnerCampaignApprovalService
) {

    @GetMapping
    suspend fun listDrafts(
        @RequestParam(required = false) partnerId: UUID?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): PagedResult<CampaignDraftResponse> =
        partnerCampaignService.listDrafts(partnerId, page, size)
            .mapItems { it.toDto() }

    @PostMapping("/{draftId}/approve")
    suspend fun approveDraft(
        @PathVariable draftId: UUID,
        @RequestBody request: CampaignApprovalRequest
    ) = partnerCampaignApprovalService.approveDraft(
        draftId,
        PartnerCampaignApprovalCommand(
            gift = request.gift.toDomainGift(),
            campaign = request.campaign.toDomainCampaign()
        )
    )

    private fun PartnerCampaignDraft.toDto() =
        CampaignDraftResponse(id, partnerId, state.name, storeIds)
}
