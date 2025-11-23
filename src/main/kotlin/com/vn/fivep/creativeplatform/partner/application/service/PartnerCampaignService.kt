package com.vn.fivep.creativeplatform.partner.application.service

import com.vn.fivep.creativeplatform.partner.application.security.PartnerPermissionService
import com.vn.fivep.creativeplatform.partner.application.security.PartnerPrincipal
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerCampaignDraft
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerCampaignDraftState
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerGiftTemplate
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerCampaignDraftRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerRepository
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import com.vn.fivep.creativeplatform.rewards.domain.model.GiftConditionPartnerScope
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class PartnerCampaignService(
    private val partnerCampaignDraftRepository: PartnerCampaignDraftRepository,
    private val permissionService: PartnerPermissionService,
    private val partnerRepository: PartnerRepository
) {

    suspend fun createDraft(command: CampaignDraftCommand, principal: PartnerPrincipal): PartnerCampaignDraft {
        require(permissionService.canSubmitCampaignDraft(command.partnerId, principal)) { "Not allowed" }
        val partner = partnerRepository.findById(command.partnerId) ?: error("Partner not found")
        val giftTemplate = command.giftTemplate.enrichWithPartnerContext(
            partnerId = command.partnerId,
            storeIds = command.storeIds,
            defaultServiceIds = partner.defaultServiceIds
        )
        val draft = PartnerCampaignDraft(
            partnerId = command.partnerId,
            storeIds = command.storeIds,
            giftTemplate = giftTemplate,
            campaignTemplate = command.campaignTemplate,
            notes = command.notes,
            createdBy = principal.staffId,
            updatedBy = principal.staffId,
            state = PartnerCampaignDraftState.DRAFT
        )
        return partnerCampaignDraftRepository.save(draft)
    }

    suspend fun submitDraft(draftId: UUID, principal: PartnerPrincipal): PartnerCampaignDraft {
        val draft = partnerCampaignDraftRepository.findById(draftId) ?: error("Draft not found")
        require(draft.partnerId == principal.partnerId) { "Not allowed" }
        require(permissionService.canSubmitCampaignDraft(draft.partnerId, principal)) { "Not allowed" }
        val submitted = draft.submit(principal.staffId)
        return partnerCampaignDraftRepository.save(submitted)
    }

    suspend fun getDraft(id: UUID, principal: PartnerPrincipal): PartnerCampaignDraft {
        val draft = partnerCampaignDraftRepository.findById(id) ?: error("Draft not found")
        require(draft.partnerId == principal.partnerId) { "Not allowed" }
        return draft
    }

    suspend fun getDraft(id: UUID): PartnerCampaignDraft =
        partnerCampaignDraftRepository.findById(id) ?: error("Draft not found")

    suspend fun listDrafts(partnerId: UUID?, page: Int, size: Int): PagedResult<PartnerCampaignDraft> =
        partnerCampaignDraftRepository.search(partnerId, null, page, size)

    private fun PartnerGiftTemplate.enrichWithPartnerContext(
        partnerId: UUID,
        storeIds: Set<UUID>,
        defaultServiceIds: List<String>
    ): PartnerGiftTemplate {
        val mergedServiceIds = (condition.serviceIds + defaultServiceIds).distinct()
        val filteredScopes = condition.partners.filterNot { it.partnerId == partnerId }
        val scope = GiftConditionPartnerScope(
            partnerId = partnerId,
            storeIds = storeIds.toList()
        )
        val partners = filteredScopes + scope
        return copy(
            condition = condition.copy(
                serviceIds = mergedServiceIds,
                partners = partners
            )
        )
    }
}
