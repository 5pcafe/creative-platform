package com.vn.fivep.creativeplatform.rewards.application.service

import com.vn.fivep.creativeplatform.membership.domain.event.PointsRefunded
import jakarta.annotation.PreDestroy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component

@Component
class RewardsEventHandler(
    private val rewardsService: RewardsService
) {

    private val coroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @EventListener
    fun onPointsRefunded(event: PointsRefunded) {
        val correlationId = event.correlationId ?: return
        coroutineScope.launch {
            rewardsService.revokeGift(
                issuedGiftId = correlationId,
                reason = "POINTS_REFUND",
                correlationId = correlationId
            )
        }
    }

    @PreDestroy
    fun shutdown() {
        coroutineScope.cancel()
    }
}
