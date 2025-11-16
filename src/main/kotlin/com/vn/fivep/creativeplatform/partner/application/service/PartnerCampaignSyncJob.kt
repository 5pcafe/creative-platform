package com.vn.fivep.creativeplatform.partner.application.service

import com.vn.fivep.creativeplatform.partner.domain.model.PartnerCampaignDraftState
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerCampaignDraftRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerCampaignSyncRepository
import jakarta.annotation.PreDestroy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
class PartnerCampaignSyncJob(
    private val partnerCampaignSyncRepository: PartnerCampaignSyncRepository,
    private val partnerCampaignDraftRepository: PartnerCampaignDraftRepository,
    private val approvalService: PartnerCampaignApprovalService
) {

    private val logger = LoggerFactory.getLogger(PartnerCampaignSyncJob::class.java)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Scheduled(cron = "0 */10 * * * *")
    fun retryFailed() {
        scope.launch {
            partnerCampaignSyncRepository.findFailed().collect { sync ->
                val draft = partnerCampaignDraftRepository.findById(sync.draftId)
                if (draft != null && draft.state == PartnerCampaignDraftState.SUBMITTED) {
                    val command = PartnerCampaignApprovalCommand(
                        gift = draft.giftTemplate,
                        campaign = draft.campaignTemplate
                    )
                    approvalService.approveDraft(sync.draftId, command)
                }
            }
        }
    }

    @PreDestroy
    fun shutdown() {
        scope.cancel()
    }
}
