package com.vn.fivep.creativeplatform.rewards.domain.model

import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

data class Redemption(
    val id: UUID? = null,
    val issuedGiftId: UUID,
    val storeId: UUID?,
    val partnerId: UUID?,
    val staffId: UUID?,
    val amount: BigDecimal?,
    val createdAt: Instant? = null
)
