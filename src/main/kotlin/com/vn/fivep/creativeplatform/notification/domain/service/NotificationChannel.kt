package com.vn.fivep.creativeplatform.notification.domain.service

import com.vn.fivep.creativeplatform.notification.domain.model.ChannelType
import com.vn.fivep.creativeplatform.notification.domain.model.NotificationResult
import com.vn.fivep.creativeplatform.notification.domain.model.NotificationTemplate

interface NotificationChannel<T : NotificationTemplate> {
    val channelType: ChannelType
    suspend fun send(template: T): NotificationResult
}
