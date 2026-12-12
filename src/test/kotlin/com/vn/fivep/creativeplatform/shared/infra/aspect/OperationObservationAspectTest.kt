package com.vn.fivep.creativeplatform.shared.infra.aspect

import io.micrometer.core.instrument.MeterRegistry
import io.micrometer.core.instrument.observation.DefaultMeterObservationHandler
import io.micrometer.core.instrument.simple.SimpleMeterRegistry
import io.micrometer.observation.ObservationRegistry
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.springframework.context.annotation.AnnotationConfigApplicationContext
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.EnableAspectJAutoProxy
import org.springframework.stereotype.Repository
import org.springframework.stereotype.Service
import java.util.concurrent.TimeUnit
import kotlin.test.assertNull
import kotlin.test.assertTrue

@Service
class SlowService {
    suspend fun work(): String {
        delay(150)
        return "ok"
    }
}

@Repository
class SomeRepository {
    suspend fun load(): String = "row"
}

@Configuration
@EnableAspectJAutoProxy
class AspectTestConfig {
    @Bean fun meterRegistry(): MeterRegistry = SimpleMeterRegistry()

    @Bean fun observationRegistry(meters: MeterRegistry): ObservationRegistry =
        ObservationRegistry.create().also { it.observationConfig().observationHandler(DefaultMeterObservationHandler(meters)) }

    @Bean fun aspect(registry: ObservationRegistry) = OperationObservationAspect(registry)
    @Bean fun slowService() = SlowService()
    @Bean fun someRepository() = SomeRepository()
}

class OperationObservationAspectTest {

    private val ctx = AnnotationConfigApplicationContext(AspectTestConfig::class.java)
    private val meters = ctx.getBean(MeterRegistry::class.java)

    @AfterEach
    fun close() = ctx.close()

    @Test
    fun `suspend service method is timed until it finishes`() = runBlocking {
        ctx.getBean(SlowService::class.java).work()

        val timer = meters.find("fivep.operation").tag("method", "work").timer()
            ?: error("no timer recorded for work()")
        val ms = timer.totalTime(TimeUnit.MILLISECONDS)
        assertTrue(ms >= 140, "expected the timer to cover the 150 ms delay, but it recorded $ms ms")
    }

    @Test
    fun `repository methods are not observed`() = runBlocking {
        ctx.getBean(SomeRepository::class.java).load()

        assertNull(meters.find("fivep.operation").tag("method", "load").timer())
    }
}
