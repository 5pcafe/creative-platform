package com.vn.fivep.creativeplatform.partner.application.service

import com.vn.fivep.creativeplatform.partner.application.security.PartnerPermissionService
import com.vn.fivep.creativeplatform.partner.application.security.PartnerPrincipal
import com.vn.fivep.creativeplatform.partner.domain.model.CampaignFundingMode
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerCampaignDraft
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerCampaignDraftState
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerGiftTemplate
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerCampaignDraftRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerRepository
import com.vn.fivep.creativeplatform.rewards.application.service.RewardsService
import com.vn.fivep.creativeplatform.rewards.domain.model.Campaign
import com.vn.fivep.creativeplatform.rewards.domain.model.CampaignStatus
import com.vn.fivep.creativeplatform.rewards.domain.model.GiftConditionPartnerScope
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class PartnerCampaignService(
    private val partnerCampaignDraftRepository: PartnerCampaignDraftRepository,
    private val permissionService: PartnerPermissionService,
    private val partnerRepository: PartnerRepository,
    private val partnerBudgetService: PartnerBudgetService,
    private val partnerCampaignApprovalService: PartnerCampaignApprovalService,
    private val rewardsService: RewardsService
) {

    private val logger = LoggerFactory.getLogger(PartnerCampaignService::class.java)

    suspend fun createDraft(command: CampaignDraftCommand, principal: PartnerPrincipal): PartnerCampaignDraft {
        require(permissionService.canSubmitCampaignDraft(command.partnerId, principal)) { "Not allowed" }
        val partner = partnerRepository.findById(command.partnerId) ?: error("Partner not found")
        val giftTemplate = command.giftTemplate.enrichWithPartnerContext(
            partnerId = command.partnerId,
            storeIds = command.storeIds,
            defaultServiceIds = partner.defaultServiceIds
        )
        var draft = PartnerCampaignDraft(
            partnerId = command.partnerId,
            storeIds = command.storeIds,
            giftTemplate = giftTemplate,
            campaignTemplate = command.campaignTemplate,
            notes = command.notes,
            fundingMode = command.fundingMode,
            createdBy = principal.staffId,
            updatedBy = principal.staffId,
            state = PartnerCampaignDraftState.DRAFT
        )
        draft = partnerCampaignDraftRepository.save(draft)

        return if (command.fundingMode == CampaignFundingMode.PARTNER_BUDGET) {
            handleBudgetDraft(command, draft)
        } else {
            draft
        }
    }

    suspend fun submitDraft(draftId: UUID, principal: PartnerPrincipal): PartnerCampaignDraft {
        val draft = partnerCampaignDraftRepository.findById(draftId) ?: error("Draft not found")
        require(draft.partnerId == principal.partnerId) { "Not allowed" }
        require(permissionService.canSubmitCampaignDraft(draft.partnerId, principal)) { "Not allowed" }
        require(draft.fundingMode == CampaignFundingMode.PLATFORM_POINTS) { "Budget-funded drafts are auto-approved" }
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

    suspend fun listCampaigns(
        partnerId: UUID,
        page: Int,
        size: Int,
        name: String?,
        status: CampaignStatus?
    ): PagedResult<Campaign> =
        rewardsService.listCampaignsByPartner(partnerId, page, size, name, status)

    suspend fun getCampaign(partnerId: UUID, campaignId: UUID): Campaign =
        rewardsService.getCampaignForPartner(partnerId, campaignId)

    private suspend fun handleBudgetDraft(
        command: CampaignDraftCommand,
        persistedDraft: PartnerCampaignDraft
    ): PartnerCampaignDraft {
        val budgetId = command.budgetId ?: error("budgetId is required for budget funding")
        val budgetAmount = command.budgetAmount ?: error("budgetAmount is required for budget funding")
        val totalStock = command.campaignTemplate.totalStock ?: error("totalStock is required for budget funding")
        require(totalStock > 0) { "totalStock must be positive" }

        val hold = partnerBudgetService.holdForDraft(
            BudgetHoldCommand(
                partnerId = command.partnerId,
                budgetId = budgetId,
                campaignDraftId = persistedDraft.id ?: error("Draft missing id after save"),
                amount = budgetAmount,
                totalStock = totalStock
            )
        )

        var draftWithBudget = persistedDraft.copy(
            campaignTemplate = persistedDraft.campaignTemplate.copy(
                totalStock = totalStock,
                price = hold.unitPrice
            ),
            fundingMode = CampaignFundingMode.PARTNER_BUDGET,
            budgetId = budgetId,
            budgetAllocationId = hold.id,
            budgetAmount = budgetAmount,
            state = PartnerCampaignDraftState.SUBMITTED
        )
        draftWithBudget = partnerCampaignDraftRepository.save(draftWithBudget)

        return try {
            partnerCampaignApprovalService.approveDraft(draftWithBudget.id ?: error("Draft missing id"))
            partnerCampaignDraftRepository.findById(draftWithBudget.id!!) ?: draftWithBudget
        } catch (ex: Exception) {
            logger.warn("Failed to auto-approve budget-funded draft {}", draftWithBudget.id, ex)
            hold.id?.let { partnerBudgetService.releaseAllocation(it) }
            throw ex
        }
    }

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
