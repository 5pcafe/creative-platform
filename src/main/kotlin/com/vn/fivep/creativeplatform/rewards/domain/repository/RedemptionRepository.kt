package com.vn.fivep.creativeplatform.rewards.domain.repository

import com.vn.fivep.creativeplatform.rewards.domain.model.Redemption
import java.util.UUID

interface RedemptionRepository {
    suspend fun save(redemption: Redemption): Redemption
    suspend fun findByIssuedGift(issuedGiftId: UUID): Redemption?
}
