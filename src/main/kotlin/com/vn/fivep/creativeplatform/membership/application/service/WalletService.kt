package com.vn.fivep.creativeplatform.membership.application.service

import com.vn.fivep.creativeplatform.membership.domain.model.Wallet
import com.vn.fivep.creativeplatform.membership.domain.model.WalletTransaction
import com.vn.fivep.creativeplatform.membership.domain.model.WalletTransactionType
import com.vn.fivep.creativeplatform.membership.domain.repository.WalletRepository
import com.vn.fivep.creativeplatform.membership.domain.repository.WalletTransactionRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID
import kotlin.math.max

@Service
class WalletService(
    private val walletRepository: WalletRepository,
    private val transactionRepository: WalletTransactionRepository
) {

    suspend fun getByUserId(userId: String): Wallet? =
        walletRepository.findByUserId(userId)

    @Transactional
    suspend fun ensureWallet(userId: String): Wallet =
        walletRepository.findByUserId(userId)
            ?: walletRepository.save(
                Wallet(
                    userId = userId,
                    availablePoints = 0,
                    redeemedPoints = 0,
                    lifetimeAccrued = 0
                )
            )

    @Transactional
    suspend fun earn(
        userId: String,
        points: Long,
        reason: String,
        correlationId: UUID?
    ): WalletOperationResult {
        require(points > 0) { "Points must be positive" }
        val wallet = ensureWallet(userId)

        val newAvailable = safeAdd(wallet.availablePoints, points)
        val newLifetime = safeAdd(wallet.lifetimeAccrued, points)

        val updated = wallet.withBalances(
            available = newAvailable,
            redeemed = wallet.redeemedPoints,
            lifetime = newLifetime
        )
        val savedWallet = walletRepository.save(updated)
        val tx = transactionRepository.save(
            WalletTransaction(
                walletId = savedWallet.id ?: error("Wallet persisted without id"),
                type = WalletTransactionType.EARN,
                points = points,
                reason = reason,
                correlationId = correlationId
            )
        )
        return WalletOperationResult(savedWallet, tx)
    }

    @Transactional
    suspend fun spend(
        userId: String,
        points: Long,
        reason: String,
        correlationId: UUID?
    ): WalletOperationResult {
        require(points > 0) { "Points must be positive" }
        val wallet = ensureWallet(userId)
        require(wallet.availablePoints >= points) { "Insufficient balance" }

        val newAvailable = wallet.availablePoints - points
        val newRedeemed = safeAdd(wallet.redeemedPoints, points)

        val updated = wallet.withBalances(
            available = newAvailable,
            redeemed = newRedeemed,
            lifetime = wallet.lifetimeAccrued
        )
        val savedWallet = walletRepository.save(updated)
        val tx = transactionRepository.save(
            WalletTransaction(
                walletId = savedWallet.id ?: error("Wallet persisted without id"),
                type = WalletTransactionType.SPEND,
                points = points,
                reason = reason,
                correlationId = correlationId
            )
        )
        return WalletOperationResult(savedWallet, tx)
    }

    @Transactional
    suspend fun refund(
        userId: String,
        points: Long,
        reason: String,
        correlationId: UUID?
    ): WalletOperationResult {
        require(points > 0) { "Points must be positive" }
        val wallet = ensureWallet(userId)

        val newAvailable = safeAdd(wallet.availablePoints, points)
        val adjustedRedeemed = max(0, wallet.redeemedPoints - points)

        val updated = wallet.withBalances(
            available = newAvailable,
            redeemed = adjustedRedeemed,
            lifetime = wallet.lifetimeAccrued
        )
        val savedWallet = walletRepository.save(updated)
        val tx = transactionRepository.save(
            WalletTransaction(
                walletId = savedWallet.id ?: error("Wallet persisted without id"),
                type = WalletTransactionType.REFUND,
                points = points,
                reason = reason,
                correlationId = correlationId
            )
        )
        return WalletOperationResult(savedWallet, tx)
    }

    private fun safeAdd(a: Long, b: Long): Long =
        kotlin.runCatching { Math.addExact(a, b) }
            .getOrElse { throw IllegalArgumentException("Point balance overflow") }
}

data class WalletOperationResult(
    val wallet: Wallet,
    val transaction: WalletTransaction
)
