package com.vn.fivep.creativeplatform.backoffice

import org.springframework.modulith.ApplicationModule

@ApplicationModule(
    displayName = "Backoffice",
    allowedDependencies = [
        "challenge::challenge-application-service",
        "challenge :: challenge-domain-model",
        "shared :: application-model"
    ]
)
class ModuleMetadata {
}