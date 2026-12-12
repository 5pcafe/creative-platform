package com.vn.fivep.creativeplatform.shared.infra.aspect

import io.micrometer.observation.Observation
import io.micrometer.observation.ObservationRegistry
import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect
import org.aspectj.lang.reflect.MethodSignature
import org.springframework.stereotype.Component

@Component
@Aspect
class OperationObservationAspect (
    private val registry: ObservationRegistry,
) {

    @Around("@within(org.springframework.stereotype.Service)")
    fun observeService(pjp: ProceedingJoinPoint): Any? =
        observe(pjp, layer = "service")

    @Around("@within(org.springframework.stereotype.Repository)")
    fun observeRepository(pjp: ProceedingJoinPoint): Any? =
        observe(pjp, layer = "repository")

    @Around("@within(org.springframework.web.bind.annotation.RestController)")
    fun observeRestController(pjp: ProceedingJoinPoint): Any? =
        observe(pjp, layer = "controller")


    @Around(
        "@within(org.springframework.stereotype.Component) && " +
                "!@within(org.springframework.stereotype.Service) && " +
                "!@within(org.springframework.stereotype.Repository) && " +
                "!@within(org.springframework.web.bind.annotation.RestController)"
    )
    fun observeComponent(pjp: ProceedingJoinPoint): Any? =
        observe(pjp, layer = "component")

    private fun observe(pjp: ProceedingJoinPoint, layer: String): Any? {
        val signature = pjp.signature as MethodSignature
        val declaringClass = signature.declaringType
        val className = declaringClass.simpleName
        val methodName = signature.name
        val packageName = declaringClass.`package`.name
        val module = extractModule(packageName)

        val observation = Observation.start("fivep.operation", registry)
            .lowCardinalityKeyValue("module", module)
            .lowCardinalityKeyValue("layer", layer)
            .lowCardinalityKeyValue("class", className)
            .lowCardinalityKeyValue("method", methodName)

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


    private fun extractModule(pkg: String): String {
        val prefix = "com.vn.fivep.creativeplatform."
        if (!pkg.startsWith(prefix)) return "unknown"
        return pkg.removePrefix(prefix).substringBefore(".")
    }

}