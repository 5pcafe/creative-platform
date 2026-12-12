package com.vn.fivep.creativeplatform.rewards.application.service

import jakarta.annotation.PreDestroy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
class CampaignLifecycleJob(
    private val rewardsService: RewardsService
) {

    private val logger = LoggerFactory.getLogger(CampaignLifecycleJob::class.java)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Scheduled(cron = "0 */1 * * * *")
    fun transition() {
        logger.info("update campaign status job triggered")
        scope.launch {
            val result = rewardsService.transitionScheduledCampaigns()
            val activated = result.activated.size
            val ended = result.ended.size
            if (activated > 0 || ended > 0) {
                logger.info("Automatically activated {} campaigns and ended {}", activated, ended)
            }
        }
    }

    @PreDestroy
    fun shutdown() {
        scope.cancel()
    }
}
