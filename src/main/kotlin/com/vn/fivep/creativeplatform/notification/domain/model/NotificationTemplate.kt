package com.vn.fivep.creativeplatform.notification.domain.model

interface NotificationTemplate {
    fun getChannel(): ChannelType
}

enum class ChannelType {
    EMAIL,
    ZNS
}