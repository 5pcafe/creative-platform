package com.vn.fivep.creativeplatform.shared

import org.springframework.context.annotation.ComponentScan
import org.springframework.modulith.ApplicationModule
import org.springframework.modulith.PackageInfo

@PackageInfo
@ApplicationModule(
    displayName = "Shared",
    type = ApplicationModule.Type.OPEN
)
@ComponentScan(basePackages = ["com.vn.fivep.creativeplatform"])
class ModuleMetadata {
}