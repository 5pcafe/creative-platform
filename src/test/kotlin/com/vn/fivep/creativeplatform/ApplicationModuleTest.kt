package com.vn.fivep.creativeplatform

import org.junit.jupiter.api.Test
import org.springframework.modulith.core.ApplicationModules
import org.springframework.modulith.docs.Documenter


class ApplicationModuleTest {

    @Test
    fun modularityTest() {
        val modules = ApplicationModules.of(CreativeplatformApplication::class.java)

        println(modules)

        modules.verify()
    }

    @Test
    fun generateDocumentation() {
        val documenter = Documenter(CreativeplatformApplication::class.java)
        documenter.writeDocumentation()
    }
}
