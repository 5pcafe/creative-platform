package com.vn.fivep.creativeplatform.membership.application.service

import com.vn.fivep.creativeplatform.membership.domain.event.PointsEarned
import com.vn.fivep.creativeplatform.membership.domain.event.PointsRefunded
import com.vn.fivep.creativeplatform.membership.domain.event.PointsSpentAuthorized
import com.vn.fivep.creativeplatform.membership.domain.event.PointsSpentCommitted
import com.vn.fivep.creativeplatform.membership.domain.model.Wallet
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.UUID

@Service
class WalletFacade(
    private val walletService: WalletService,
    private val publisher: ApplicationEventPublisher
) {

    suspend fun getWallet(userId: String): Wallet? =
        walletService.getByUserId(userId)

    suspend fun getOrCreateWallet(userId: String): Wallet =
        walletService.ensureWallet(userId)

    suspend fun earn(command: WalletOperationCommand): Wallet {
        val result = walletService.earn(
            command.userId,
            command.points,
            command.reason,
            command.correlationId
        )
        publisher.publishEvent(
            PointsEarned(
                userId = command.userId,
                points = toEventPoints(result.transaction.points),
                reason = command.reason,
                occurredAt = occurredAt(result.transaction.createdAt),
                correlationId = command.correlationId
            )
        )
        return result.wallet
    }


    suspend fun authorizeSpend(command: WalletOperationCommand): WalletOperationResult {
        val result = walletService.spend(
            command.userId,
            command.points,
            command.reason,
            command.correlationId
        )
        publisher.publishEvent(
            PointsSpentAuthorized(
                userId = command.userId,
                points = toEventPoints(result.transaction.points),
                reason = command.reason,
                occurredAt = occurredAt(result.transaction.createdAt),
                correlationId = command.correlationId
            )
        )
        return result
    }

    suspend fun spend(command: WalletOperationCommand): Wallet {
        val result = authorizeSpend(command)
        publishCommitEvent(
            command.userId,
            command.reason,
            command.correlationId,
            result.transaction.points,
            occurredAt(result.transaction.createdAt)
        )
        return result.wallet
    }

    suspend fun commitSpend(command: WalletOperationCommand) {
        publishCommitEvent(
            command.userId,
            command.reason,
            command.correlationId,
            command.points,
            Instant.now()
        )
    }

    suspend fun refund(command: WalletOperationCommand): Wallet {
        val result = walletService.refund(
            command.userId,
            command.points,
            command.reason,
            command.correlationId
        )
        publisher.publishEvent(
            PointsRefunded(
                userId = command.userId,
                points = toEventPoints(result.transaction.points),
                reason = command.reason,
                occurredAt = occurredAt(result.transaction.createdAt),
                correlationId = command.correlationId
            )
        )
        return result.wallet
    }

    private fun publishCommitEvent(
        userId: String,
        reason: String,
        correlationId: UUID?,
        points: Long,
        occurredAt: Instant
    ) {
        publisher.publishEvent(
            PointsSpentCommitted(
                userId = userId,
                points = toEventPoints(points),
                reason = reason,
                occurredAt = occurredAt,
                correlationId = correlationId
            )
        )
    }

    private fun toEventPoints(points: Long): Int {
        require(points in 0..Int.MAX_VALUE) { "Points must fit into Int for events" }
        return points.toInt()
    }

    private fun occurredAt(instant: Instant?): Instant =
        instant ?: Instant.now()
}

data class WalletOperationCommand(
    val userId: String,
    val points: Long,
    val reason: String,
    val correlationId: UUID?
)
