package com.vn.fivep.creativeplatform.membership.api.dto

import io.swagger.v3.oas.annotations.media.Schema

data class WalletOperationRequest(
    @Schema(description = "Phone number / user id owning the wallet", example = "0987654321")
    val userId: String,

    @Schema(description = "Positive number of points", example = "10")
    val points: Long,

    @Schema(description = "Reason for the operation", example = "CHALLENGE_EVALUATION")
    val reason: String,

    @Schema(description = "Correlation id for downstream saga coordination", example = "5f77c36e-58a9-4fcf-83ec-dfe7286214b9", required = false)
    val correlationId: String?
)
