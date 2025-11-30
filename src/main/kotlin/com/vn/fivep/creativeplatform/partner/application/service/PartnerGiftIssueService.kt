package com.vn.fivep.creativeplatform.partner.application.service

import com.vn.fivep.creativeplatform.partner.domain.model.CampaignFundingMode
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerIssueRequest
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerIssueState
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerIssueType
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerIssueRequestRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerCampaignSyncRepository
import com.vn.fivep.creativeplatform.rewards.application.service.IssueByPointsCommand
import com.vn.fivep.creativeplatform.rewards.application.service.IssueByPointsSagaService
import com.vn.fivep.creativeplatform.rewards.application.service.RewardsService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class PartnerGiftIssueService(
    private val issueByPointsSagaService: IssueByPointsSagaService,
    private val partnerIssueRequestRepository: PartnerIssueRequestRepository,
    private val rewardsService: RewardsService,
    private val partnerCampaignSyncRepository: PartnerCampaignSyncRepository
) {

    @Transactional
    suspend fun issue(command: IssueGiftCommand): PartnerIssueRequest {
        var request = PartnerIssueRequest(
            partnerId = command.partnerId,
            storeId = command.storeId,
            staffId = command.staffId,
            campaignId = command.campaignId,
            userId = command.userId,
            billId = command.billId,
            billAmount = command.billAmount,
            type = if (command.issueByPoints) PartnerIssueType.POINTS else PartnerIssueType.MANUAL,
            state = PartnerIssueState.REQUESTED
        )
        request = partnerIssueRequestRepository.save(request)

        val fundingMode = partnerCampaignSyncRepository.findByCampaignId(command.campaignId)
            ?.fundingMode ?: CampaignFundingMode.PLATFORM_POINTS
        val issueByPoints = command.issueByPoints && fundingMode == CampaignFundingMode.PLATFORM_POINTS

        val issuedGift = if (issueByPoints) {
            issueByPointsSagaService.issueByPoints(
                IssueByPointsCommand(
                    userId = command.userId,
                    campaignId = command.campaignId,
                    partnerId = command.partnerId,
                    storeId = command.storeId,
                    staffId = command.staffId,
                    billId = command.billId,
                    billAmount = command.billAmount
                )
            )
        } else {
            rewardsService.issueManualGift(
                campaignId = command.campaignId,
                userId = command.userId,
                partnerId = command.partnerId,
                storeId = command.storeId,
                staffId = command.staffId,
                billId = command.billId,
                billAmount = command.billAmount
            )
        }

        request = partnerIssueRequestRepository.save(request.markIssued(issuedGift.id ?: error("Issued gift missing id")))
        return request
    }
}
