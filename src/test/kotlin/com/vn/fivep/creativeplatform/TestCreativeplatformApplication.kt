package com.vn.fivep.creativeplatform

import org.springframework.boot.fromApplication
import org.springframework.boot.with


fun main(args: Array<String>) {
	fromApplication<CreativeplatformApplication>().with(TestcontainersConfiguration::class).run(*args)
}
