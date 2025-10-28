package com.vn.fivep.creativeplatform.shop

import org.springframework.modulith.ApplicationModule
import org.springframework.modulith.PackageInfo

@PackageInfo
@ApplicationModule(
    displayName = "Shop",
    allowedDependencies = [
        "shared::persistence",
        "shared::application-model",
        "rewards::domain-model",
        "rewards::domain-repository"
    ]
)
class ModuleMetaData
