package com.vn.fivep.creativeplatform.notification.domain.model

data class EmailPlainTextTemplate(
    val to: String,
    val subject: String,
    val body: String,
): NotificationTemplate {
    override fun getChannel(): ChannelType = ChannelType.EMAIL
}