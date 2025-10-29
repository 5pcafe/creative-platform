package com.vn.fivep.creativeplatform.rewards.domain.model

data class GiftCondition(
    val serviceIds: List<String>,
    val refId: String? = null,
    val refName: String? = null,
    val note: String? = null
)
