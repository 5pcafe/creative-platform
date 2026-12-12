package com.vn.fivep.creativeplatform.notification.domain.model

data class EmailHtmlTemplate(
    val to: String,
    val subject: String,
    val templateName: String,
    val variables: Map<String, Any?>
) : NotificationTemplate {
    override fun getChannel() = ChannelType.EMAIL
}
