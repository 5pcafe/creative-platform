package com.vn.fivep.creativeplatform.partner.application.service

import com.vn.fivep.creativeplatform.partner.domain.model.BudgetAllocation
import com.vn.fivep.creativeplatform.partner.domain.repository.BudgetAllocationRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerCampaignSyncRepository
import com.vn.fivep.creativeplatform.rewards.application.service.RewardsService
import com.vn.fivep.creativeplatform.rewards.domain.model.CampaignStatus
import jakarta.annotation.PreDestroy
import java.time.Instant
import java.math.BigDecimal
import java.math.RoundingMode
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
class BudgetSettlementJob(
    private val budgetAllocationRepository: BudgetAllocationRepository,
    private val partnerBudgetService: PartnerBudgetService,
    private val rewardsService: RewardsService,
    private val partnerCampaignSyncRepository: PartnerCampaignSyncRepository
) {

    private val logger = LoggerFactory.getLogger(BudgetSettlementJob::class.java)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Scheduled(cron = "0 0/30 * * * *")
    fun settleCompletedCampaigns() {
        scope.launch {
            budgetAllocationRepository.findActive().collect { allocation ->
                runCatching { settleAllocation(allocation) }
                    .onFailure { logger.warn("Failed to settle allocation {}", allocation.id, it) }
            }
        }
    }

    private suspend fun settleAllocation(allocation: BudgetAllocation) {
        val campaignId = allocation.campaignId ?: return
        val campaign = rewardsService.getCampaign(campaignId)
        if (campaign.status != CampaignStatus.ENDED) return
        val consumedAmount = computeConsumedAmount(allocation, campaign.totalClaimed)
        val closed = partnerBudgetService.closeAllocation(allocation.id ?: error("Allocation missing id"), consumedAmount)
        val sync = partnerCampaignSyncRepository.findByCampaignId(campaignId) ?: return
        partnerCampaignSyncRepository.save(
            sync.copy(
                budgetAllocationId = closed.id,
                settledAt = Instant.now()
            )
        )
    }

    private fun computeConsumedAmount(allocation: BudgetAllocation, totalClaimed: Long): Long {
        if (allocation.totalStock <= 0 || allocation.platformTotal <= 0) {
            return allocation.allocatedAmount
        }
        val platformConsumed = allocation.unitPrice * totalClaimed
        if (platformConsumed <= 0) return 0
        val ratio = BigDecimal.valueOf(platformConsumed).divide(
            BigDecimal.valueOf(allocation.platformTotal),
            8,
            RoundingMode.HALF_UP
        )
        val consumed = BigDecimal.valueOf(allocation.allocatedAmount)
            .multiply(ratio)
            .setScale(0, RoundingMode.HALF_UP)
            .longValueExact()
        return consumed.coerceAtMost(allocation.allocatedAmount).coerceAtLeast(0)
    }

    @PreDestroy
    fun shutdown() {
        scope.cancel()
    }
}
