package com.vn.fivep.creativeplatform.rewards.domain.model

import java.util.UUID

data class GiftCondition(
    val serviceIds: List<String> = emptyList(),
    val partners: List<GiftConditionPartnerScope> = emptyList(),
    val refId: String? = null,
    val refName: String? = null,
    val note: String? = null
)

data class GiftConditionPartnerScope(
    val partnerId: UUID,
    val storeIds: List<UUID> = emptyList()
)
