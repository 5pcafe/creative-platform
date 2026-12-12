package com.vn.fivep.creativeplatform.partner

import org.springframework.modulith.ApplicationModule

@ApplicationModule(
    displayName = "Partner",
    type = ApplicationModule.Type.OPEN,
    allowedDependencies = [
        "shared::security",
        "shared::persistence",
        "shared::application-model",
        "shared::shared-event",
        "rewards::domain-model",
        "rewards::service",
        "membership::wallet-service",
    ]
)
class ModuleMetadata {
}
