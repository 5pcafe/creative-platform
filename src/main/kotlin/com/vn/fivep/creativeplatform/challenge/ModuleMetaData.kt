package com.vn.fivep.creativeplatform.challenge

import org.springframework.modulith.ApplicationModule
import org.springframework.modulith.PackageInfo

@PackageInfo
@ApplicationModule(
    displayName = "Challenge",
    allowedDependencies = [
        "shared::persistence",
        "shared::application-model",
        "shared::shared-event",
        "membership::membership-event"
    ]
)
class ModuleMetaData {
}
