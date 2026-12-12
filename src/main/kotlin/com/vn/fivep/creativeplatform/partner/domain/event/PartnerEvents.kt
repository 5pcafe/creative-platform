package com.vn.fivep.creativeplatform.partner.domain.event

import java.time.Instant
import java.util.UUID

data class PartnerBillRecorded(
    val partnerId: UUID,
    val storeId: UUID,
    val billId: UUID,
    val userId: String,
    val amount: Long,
    val occurredAt: Instant = Instant.now()
)

data class PartnerBillReversed(
    val partnerId: UUID,
    val storeId: UUID,
    val billId: UUID,
    val reason: String,
    val occurredAt: Instant = Instant.now()
)

data class PartnerIssueAudit(
    val partnerId: UUID,
    val storeId: UUID?,
    val staffId: UUID?,
    val issuedGiftId: UUID?,
    val state: String,
    val occurredAt: Instant = Instant.now()
)
