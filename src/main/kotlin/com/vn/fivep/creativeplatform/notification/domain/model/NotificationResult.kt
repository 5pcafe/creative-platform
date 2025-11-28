package com.vn.fivep.creativeplatform.notification.domain.model

data class NotificationResult(
    val success: Boolean,
    val messageId: String? = null,
    val error: String? = null
)