package com.vn.fivep.creativeplatform.shared.infra.config

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.registerKotlinModule
import jakarta.annotation.PostConstruct
import kotlinx.coroutines.asCoroutineDispatcher
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.task.TaskExecutor
import org.springframework.data.domain.ReactiveAuditorAware
import org.springframework.data.r2dbc.config.EnableR2dbcAuditing
import org.springframework.scheduling.annotation.EnableAsync
import org.springframework.scheduling.concurrent.ConcurrentTaskExecutor
import reactor.core.publisher.Mono
import java.time.ZoneOffset
import java.util.TimeZone
import java.util.concurrent.Executors
import kotlin.coroutines.CoroutineContext

@Configuration
@EnableAsync
@EnableR2dbcAuditing
class ApplicationConfig {

    @PostConstruct
    fun init() {
        TimeZone.setDefault(TimeZone.getTimeZone(ZoneOffset.of("+7")))
    }

    @Bean
    fun provideVirtualThreadDispatcher(): CoroutineContext =
        Executors.newVirtualThreadPerTaskExecutor().asCoroutineDispatcher()

    @Bean
    fun provideTaskExecutor(): TaskExecutor =
        ConcurrentTaskExecutor(Executors.newWorkStealingPool(16))

    @Bean
    fun auditorAware(): ReactiveAuditorAware<String> =
        ReactiveAuditorAware { Mono.just("system") }
}