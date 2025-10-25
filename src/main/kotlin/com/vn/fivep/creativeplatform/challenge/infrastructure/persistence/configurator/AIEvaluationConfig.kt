package com.vn.fivep.creativeplatform.challenge.infrastructure.persistence.configurator

import org.springframework.ai.chat.client.ChatClient
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class AIEvaluationConfig {

    @Bean
    fun provideEvaluationChatClient(builder: ChatClient.Builder): ChatClient =
        builder.build()

}