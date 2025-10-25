package com.vn.fivep.creativeplatform.shared.infra.config

import io.swagger.v3.oas.annotations.OpenAPIDefinition
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType
import io.swagger.v3.oas.annotations.info.Info
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.security.SecurityScheme
import io.swagger.v3.oas.annotations.servers.Server
import org.springframework.context.annotation.Configuration

@Configuration
@OpenAPIDefinition(
    info = Info(
        title = "Creative Platform API",
        version = "1.0",
        description = "API documentation for the Creative Platform application",
    ),
    servers = [
        Server(description = "local development server", url = "http://localhost:8080/5p-creative-platform"),
        Server(description = "production server", url = "https://api.cafechatxam.com/5p-creative-platform")
    ],
    security = [SecurityRequirement(name = "bearerAuth")]
)
@SecurityScheme(name = "bearerAuth", scheme = "bearer", type = SecuritySchemeType.HTTP, description = "JWT Bearer authentication", bearerFormat = "JWT")
class SwaggerConfig {
}