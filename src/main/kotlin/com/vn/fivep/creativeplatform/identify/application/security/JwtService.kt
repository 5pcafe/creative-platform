package com.vn.fivep.creativeplatform.identify.application.security

import com.vn.fivep.creativeplatform.identify.application.models.PlatformPrincipal

interface JwtService {
    fun generateAccessToken(principal: PlatformPrincipal, channelKey: String): String
    fun parseAccessToken(token: String): PlatformPrincipal
}
