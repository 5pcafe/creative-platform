package com.vn.fivep.creativeplatform.notification.application

import com.vn.fivep.creativeplatform.notification.domain.model.NotificationResult
import com.vn.fivep.creativeplatform.notification.domain.model.NotificationTemplate
import com.vn.fivep.creativeplatform.notification.domain.service.NotificationChannel
import com.vn.fivep.creativeplatform.notification.domain.service.NotificationService

class NotificationServiceImpl(
    channels: List<NotificationChannel<*>>
): NotificationService {

    private val channelMap = channels.associateBy { it.channelType }

    override suspend fun sendNotification(template: NotificationTemplate): NotificationResult {
        val type = template.getChannel()
        val channel = channelMap[type]
            ?: throw IllegalArgumentException("Unsupported channel: $type")

        return (channel as NotificationChannel<NotificationTemplate>).send(template)

    }

}