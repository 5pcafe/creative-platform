package com.vn.fivep.creativeplatform.membership.domain.repository

import com.vn.fivep.creativeplatform.membership.domain.model.Wallet
import java.util.UUID

interface WalletRepository {
    suspend fun save(wallet: Wallet): Wallet
    suspend fun findById(id: UUID): Wallet?
    suspend fun findByUserId(userId: String): Wallet?
}
