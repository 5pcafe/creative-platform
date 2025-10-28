package com.vn.fivep.creativeplatform.rewards

import org.springframework.modulith.ApplicationModule
import org.springframework.modulith.PackageInfo

@PackageInfo
@ApplicationModule(
    displayName = "Rewards",
    allowedDependencies = [
        "shared::persistence",
        "shared::application-model",
        "shared::shared-event",
        "membership::wallet-service",
        "membership::membership-event"
    ]
)
class ModuleMetaData
