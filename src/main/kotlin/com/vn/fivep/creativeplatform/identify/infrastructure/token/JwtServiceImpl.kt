package com.vn.fivep.creativeplatform.identify.infrastructure.token

import com.nimbusds.jose.JWSAlgorithm
import com.nimbusds.jose.JWSHeader
import com.nimbusds.jose.crypto.MACSigner
import com.nimbusds.jose.crypto.MACVerifier
import com.nimbusds.jwt.JWTClaimsSet
import com.nimbusds.jwt.SignedJWT
import com.vn.fivep.creativeplatform.identify.application.security.JwtService
import com.vn.fivep.creativeplatform.identify.application.models.PlatformPrincipal
import com.vn.fivep.creativeplatform.shared.application.security.PlatformSecurity
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.Date

@Service
class JwtServiceImpl(
    private val properties: JwtProperties
) : JwtService {

    private val secretBytes = properties.secret.toByteArray()

    override fun generateAccessToken(principal: PlatformPrincipal, channelKey: String): String {
        val now = Instant.now()
        val expiration = now.plusSeconds(properties.accessTokenTtlSeconds)

        val claimsBuilder = JWTClaimsSet.Builder()
            .subject(principal.accountId)
            .issuer(properties.issuer)
            .issueTime(Date.from(now))
            .expirationTime(Date.from(expiration))
            .claim("username", principal.username)
            .claim("accountType", principal.accountType.name)
            .claim("globalRoles", principal.globalRoles.map { it.name })
            .claim("channelKey", channelKey)

        principal.additionalClaims().forEach { (key, value) ->
            claimsBuilder.claim(key, value)
        }

        val claims = claimsBuilder.build()

        val signedJWT = SignedJWT(JWSHeader(JWSAlgorithm.HS256), claims)
        signedJWT.sign(MACSigner(secretBytes))

        return signedJWT.serialize()
    }

    override fun parseAccessToken(token: String): PlatformPrincipal {
        val signedJWT = SignedJWT.parse(token)
        val verifier = MACVerifier(secretBytes)

        if (!signedJWT.verify(verifier)) {
            throw IllegalArgumentException("JWT signature invalid")
        }

        val claims = signedJWT.jwtClaimsSet
        val expiration = claims.expirationTime?.toInstant()
        if (expiration != null && expiration.isBefore(Instant.now())) {
            throw IllegalArgumentException("JWT expired")
        }

        return PlatformSecurity.principalFromClaims(claims)
    }
}
