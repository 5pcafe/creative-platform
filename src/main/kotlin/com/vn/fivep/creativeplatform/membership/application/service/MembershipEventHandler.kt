package com.vn.fivep.creativeplatform.membership.application.service

import com.vn.fivep.creativeplatform.membership.domain.event.PointsEarnRequested
import jakarta.annotation.PreDestroy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component

@Component
class MembershipEventHandler(
    private val walletFacade: WalletFacade
) {

    private val coroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @EventListener
    fun onPointsEarnRequested(event: PointsEarnRequested) {
        if (event.points <= 0) return
        coroutineScope.launch {
            walletFacade.earn(
                WalletOperationCommand(
                    userId = event.userId,
                    points = event.points.toLong(),
                    reason = event.reason,
                    correlationId = event.correlationId
                )
            )
        }
    }

    @PreDestroy
    fun shutdown() {
        coroutineScope.cancel()
    }
}
