package com.vn.fivep.creativeplatform.partner.application.service

import com.vn.fivep.creativeplatform.partner.domain.model.CampaignFundingMode
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerCampaignDraftState
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerCampaignSync
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerCampaignSyncStatus
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerCampaignDraftRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerCampaignSyncRepository
import com.vn.fivep.creativeplatform.rewards.application.service.CampaignCommand
import com.vn.fivep.creativeplatform.rewards.application.service.GiftTypeCommand
import com.vn.fivep.creativeplatform.rewards.application.service.RewardsService
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class PartnerCampaignApprovalService(
    private val partnerCampaignDraftRepository: PartnerCampaignDraftRepository,
    private val partnerCampaignSyncRepository: PartnerCampaignSyncRepository,
    private val rewardsService: RewardsService,
    private val partnerBudgetService: PartnerBudgetService
) {

    private val logger = LoggerFactory.getLogger(PartnerCampaignApprovalService::class.java)

    @Transactional
    suspend fun approveDraft(draftId: UUID): PartnerCampaignSync {
        val draft = partnerCampaignDraftRepository.findById(draftId) ?: error("Draft not found")
        require(draft.state == PartnerCampaignDraftState.SUBMITTED || draft.state == PartnerCampaignDraftState.APPROVED) {
            "Draft must be submitted before approval"
        }

        val giftCommand = GiftTypeCommand(
            name = draft.giftTemplate.name,
            description = draft.giftTemplate.description,
            code = draft.giftTemplate.code,
            kind = draft.giftTemplate.kind,
            image = draft.giftTemplate.image,
            condition = draft.giftTemplate.condition,
            discountMaxAmount = draft.giftTemplate.discountMaxAmount,
            discountPercent = draft.giftTemplate.discountPercent,
            minBillAmount = draft.giftTemplate.minBillAmount,
            userGuide = draft.giftTemplate.userGuide
        )

        return try {
            val giftType = rewardsService.createGiftType(giftCommand)
            val campaignPayload = draft.campaignTemplate
            val campaignCommand = CampaignCommand(
                giftTypeId = giftType.id ?: error("Gift type missing id"),
                name = campaignPayload.name,
                source = campaignPayload.source,
                partnerId = draft.partnerId,
                startAt = campaignPayload.startAt,
                endAt = campaignPayload.endAt,
                perUserLimit = campaignPayload.perUserLimit,
                status = campaignPayload.status,
                totalStock = campaignPayload.totalStock,
                price = campaignPayload.price,
                giftExpiryType = campaignPayload.giftExpiryType,
                giftExpiryValue = campaignPayload.giftExpiryValue
            )
            val campaign = rewardsService.createCampaign(campaignCommand)
            val campaignId = campaign.id ?: error("Campaign missing id")

            if (draft.fundingMode == CampaignFundingMode.PARTNER_BUDGET) {
                val allocationId = draft.budgetAllocationId ?: error("Budget allocation missing for draft")
                partnerBudgetService.activateAllocation(allocationId, campaignId)
            }

            partnerCampaignDraftRepository.save(draft.copy(state = PartnerCampaignDraftState.APPROVED))

            val sync = partnerCampaignSyncRepository.findByDraftId(draftId)
                ?.markSynced(giftType.id!!, campaignId)
                ?.copy(
                    fundingMode = draft.fundingMode,
                    budgetAllocationId = draft.budgetAllocationId
                )
                ?: PartnerCampaignSync(
                    draftId = draftId,
                    partnerId = draft.partnerId,
                    giftTypeId = giftType.id,
                    campaignId = campaignId,
                    fundingMode = draft.fundingMode,
                    budgetAllocationId = draft.budgetAllocationId,
                    status = PartnerCampaignSyncStatus.SYNCED
                )
            partnerCampaignSyncRepository.save(sync)
        } catch (ex: Exception) {
            logger.error("Failed to approve campaign draft {}", draftId, ex)
            if (draft.fundingMode == CampaignFundingMode.PARTNER_BUDGET) {
                draft.budgetAllocationId?.let {
                    runCatching { partnerBudgetService.releaseAllocation(it) }
                        .onFailure { logger.warn("Failed to release budget allocation {}", it, ex) }
                }
            }
            val sync = partnerCampaignSyncRepository.findByDraftId(draftId)
                ?.markFailed(ex.message ?: "unknown")
                ?.copy(
                    fundingMode = draft.fundingMode,
                    budgetAllocationId = draft.budgetAllocationId
                )
                ?: PartnerCampaignSync(
                    draftId = draftId,
                    partnerId = draft.partnerId,
                    fundingMode = draft.fundingMode,
                    budgetAllocationId = draft.budgetAllocationId,
                    status = PartnerCampaignSyncStatus.SYNC_FAILED,
                    lastError = ex.message
                )
            partnerCampaignSyncRepository.save(sync)
        }
    }
}
