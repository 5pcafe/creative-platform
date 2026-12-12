package com.vn.fivep.creativeplatform.notification.domain.service

import com.vn.fivep.creativeplatform.notification.domain.model.NotificationResult
import com.vn.fivep.creativeplatform.notification.domain.model.NotificationTemplate

interface NotificationService {
    suspend fun sendNotification(template: NotificationTemplate): NotificationResult
}
