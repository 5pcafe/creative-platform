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
class ExpiryJob(
    private val rewardsService: RewardsService
) {

    private val logger = LoggerFactory.getLogger(ExpiryJob::class.java)
    private val coroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Scheduled(cron = "0 */30 * * * *")
    fun expireGifts() {
        coroutineScope.launch {
            val expired = rewardsService.expireOutstanding()
            if (expired.isNotEmpty()) {
                logger.info("Expired {} gifts", expired.size)
            }
        }
    }

    @PreDestroy
    fun shutdown() {
        coroutineScope.cancel()
    }
}
