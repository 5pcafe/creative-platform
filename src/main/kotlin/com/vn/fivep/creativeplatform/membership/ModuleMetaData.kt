package com.vn.fivep.creativeplatform.membership

import org.springframework.modulith.ApplicationModule
import org.springframework.modulith.PackageInfo

@PackageInfo
@ApplicationModule(
    displayName = "Membership",
    allowedDependencies = [
        "shared::persistence",
        "shared::application-model",
        "shared::shared-event"
    ]
)
class ModuleMetaData
