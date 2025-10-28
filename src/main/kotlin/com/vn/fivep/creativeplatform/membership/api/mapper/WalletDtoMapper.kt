package com.vn.fivep.creativeplatform.membership.api.mapper

import com.vn.fivep.creativeplatform.membership.api.dto.WalletOperationRequest
import com.vn.fivep.creativeplatform.membership.api.dto.WalletResponse
import com.vn.fivep.creativeplatform.membership.application.service.WalletOperationCommand
import com.vn.fivep.creativeplatform.membership.domain.model.Wallet
import java.util.UUID

fun WalletOperationRequest.toCommand(): WalletOperationCommand =
    WalletOperationCommand(
        userId = userId,
        points = points,
        reason = reason,
        correlationId = correlationId?.let(::parseUuidSafely)
    )

fun Wallet.toResponse(): WalletResponse =
    WalletResponse(
        id = id ?: error("Wallet missing id"),
        userId = userId,
        availablePoints = availablePoints,
        redeemedPoints = redeemedPoints,
        lifetimeAccrued = lifetimeAccrued,
        updatedAt = updatedAt
    )

private fun parseUuidSafely(raw: String): UUID =
    runCatching { UUID.fromString(raw) }
        .getOrElse { throw IllegalArgumentException("Invalid correlationId: $raw") }
