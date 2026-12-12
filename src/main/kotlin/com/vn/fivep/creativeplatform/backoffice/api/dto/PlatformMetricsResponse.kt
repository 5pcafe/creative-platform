package com.vn.fivep.creativeplatform.backoffice.api.dto

data class PlatformMetricsResponse(
    val totalUsers: Long,
    val todayNewUsers: Long,
    val totalEvaluatedSubmissions: Long,
    val todayNewEvaluatedSubmissions: Long,
    val totalIssuedGifts: Long,
    val latestSubmissions: List<SubmissionListItemResponse>
)

