//package com.vn.fivep.creativeplatform.notification.infra.service
//
//import com.vn.fivep.creativeplatform.notification.domain.model.ChannelType
//import com.vn.fivep.creativeplatform.notification.domain.model.EmailHtmlTemplate
//import com.vn.fivep.creativeplatform.notification.domain.model.EmailPlainTextTemplate
//import com.vn.fivep.creativeplatform.notification.domain.model.NotificationResult
//import com.vn.fivep.creativeplatform.notification.domain.model.NotificationTemplate
//import com.vn.fivep.creativeplatform.notification.domain.service.NotificationChannel
//import org.springframework.stereotype.Service
//
//@Service
//class EmailNotificationChannel(
//    override val channelType: ChannelType = ChannelType.EMAIL
//): NotificationChannel<NotificationTemplate> {
//
//
//    override suspend fun send(template: NotificationTemplate): NotificationResult {
//        return when(template) {
//            is EmailPlainTextTemplate -> {}
//            is EmailHtmlTemplate -> {}
//        }
//    }
//}