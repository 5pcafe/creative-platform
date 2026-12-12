package com.vn.fivep.creativeplatform.shared.infra.aspect

import io.micrometer.observation.Observation
import io.micrometer.observation.ObservationRegistry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect
import org.aspectj.lang.reflect.MethodSignature
import org.springframework.stereotype.Component
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono

/**
 * Times service and controller methods as `fivep.operation`.
 *
 * Suspend functions, Mono/Flux and Flow are timed from subscription until they complete:
 * for a suspend function Spring hands the advice a Mono, so stopping the observation when
 * proceed() returns would only measure how long it took to build that Mono.
 */
@Component
@Aspect
class OperationObservationAspect(
    private val registry: ObservationRegistry,
) {

    @Around("@within(org.springframework.stereotype.Service)")
    fun observeService(pjp: ProceedingJoinPoint): Any? =
        observe(pjp, layer = "service")

    @Around("@within(org.springframework.web.bind.annotation.RestController)")
    fun observeRestController(pjp: ProceedingJoinPoint): Any? =
        observe(pjp, layer = "controller")

    private fun observe(pjp: ProceedingJoinPoint, layer: String): Any? {
        val signature = pjp.signature as MethodSignature
        val declaringClass = signature.declaringType

        val observation = Observation.createNotStarted("fivep.operation", registry)
            .lowCardinalityKeyValue("module", extractModule(declaringClass.`package`.name))
            .lowCardinalityKeyValue("layer", layer)
            .lowCardinalityKeyValue("class", declaringClass.simpleName)
            .lowCardinalityKeyValue("method", signature.name)

        if (isAsync(signature)) {
            val result = pjp.proceed()
            return when (result) {
                is Mono<*> -> Mono.defer { observation.start(); result }
                    .doOnError(observation::error)
                    .doFinally { observation.stop() }
                is Flux<*> -> Flux.defer { observation.start(); result }
                    .doOnError(observation::error)
                    .doFinally { observation.stop() }
                is Flow<*> -> result
                    .onStart { observation.start() }
                    .onCompletion { ex -> ex?.let(observation::error); observation.stop() }
                else -> result
            }
        }

        observation.start()
        try {
            observation.openScope().use {
                return pjp.proceed()
            }
        } catch (ex: Throwable) {
            observation.error(ex)
            throw ex
        } finally {
            observation.stop()
        }
    }

    private fun isAsync(signature: MethodSignature): Boolean {
        val method = signature.method
        val returnType = method.returnType
        val isSuspend = method.parameterTypes.lastOrNull() == kotlin.coroutines.Continuation::class.java
        return isSuspend ||
            Mono::class.java.isAssignableFrom(returnType) ||
            Flux::class.java.isAssignableFrom(returnType) ||
            Flow::class.java.isAssignableFrom(returnType)
    }

    private fun extractModule(pkg: String): String {
        val prefix = "com.vn.fivep.creativeplatform."
        if (!pkg.startsWith(prefix)) return "unknown"
        return pkg.removePrefix(prefix).substringBefore(".")
    }
}
