package com.vn.fivep.creativeplatform.shared.application.model

import java.time.Instant

data class PlatformUser(
    val userId: String = "", //use phone number as userId
    val fullName: String = "",
    val birthYear: Int = 0,
    val email: String = "",
    var createdDate: Instant? = null,
)

data class PlatFormUserQuery(
    val name: String = "",
    val userId: String = "",
    val email: String = ""
)

data class UserCounter(
    val totalUser: Long,
    val todayNewUser: Long,
)