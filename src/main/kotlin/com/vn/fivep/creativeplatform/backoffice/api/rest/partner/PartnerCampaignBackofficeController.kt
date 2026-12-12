package com.vn.fivep.creativeplatform.backoffice.api.rest.partner

import com.vn.fivep.creativeplatform.partner.api.dto.CampaignDraftDetailResponse
import com.vn.fivep.creativeplatform.partner.api.dto.CampaignDraftResponse
import com.vn.fivep.creativeplatform.partner.api.dto.toDetailResponse
import com.vn.fivep.creativeplatform.partner.api.dto.toResponse
import com.vn.fivep.creativeplatform.partner.api.rest.mapItems
import com.vn.fivep.creativeplatform.partner.application.service.PartnerCampaignApprovalService
import com.vn.fivep.creativeplatform.partner.application.service.PartnerCampaignService
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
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
            .mapItems { it.toResponse() }

    @GetMapping("/{draftId}")
    suspend fun getDraft(@PathVariable draftId: UUID): CampaignDraftDetailResponse =
        partnerCampaignService.getDraft(draftId).toDetailResponse()

    @PostMapping("/{draftId}/approve")
    suspend fun approveDraft(@PathVariable draftId: UUID) =
        partnerCampaignApprovalService.approveDraft(draftId)
}
