package com.vn.fivep.creativeplatform.backoffice

import org.springframework.modulith.ApplicationModule

@ApplicationModule(
    displayName = "Backoffice",
    allowedDependencies = [
        "challenge::challenge-application-service",
        "challenge::challenge-domain-model",
        "challenge::dto",
        "shared::application-model",
        "shared::persistence",
        "shop::service",
        "shop::domain-model",
        "rewards::service",
        "rewards::domain-model",
        "storage",
        "partner::partner-application-service",
        "partner::partner-api-dto",
        "partner::model"
    ]
)
class ModuleMetadata {
}
