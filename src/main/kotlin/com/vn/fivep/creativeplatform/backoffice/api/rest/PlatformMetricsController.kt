package com.vn.fivep.creativeplatform.backoffice.api.rest

import com.vn.fivep.creativeplatform.backoffice.api.dto.PlatformMetricsResponse
import com.vn.fivep.creativeplatform.backoffice.api.mapper.toBackofficeListItem
import com.vn.fivep.creativeplatform.backoffice.application.service.PlatformMetricsService
import com.vn.fivep.creativeplatform.challenge.application.service.QuestionSetService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/backoffice/v1/platform-metrics")
@Tag(name = "Backoffice", description = "APIs backoffice")
class PlatformMetricsController(
    private val platformMetricsService: PlatformMetricsService,
    private val questionSetService: QuestionSetService,
) {

    @GetMapping
    @Operation(
        summary = "Get platform metrics",
        description = "Return aggregate platform metrics including user, submission, and issued gift data."
    )
    suspend fun getPlatformMetrics(): ResponseEntity<PlatformMetricsResponse> {
        val metrics = platformMetricsService.getPlatformMetrics()
        val latestSubmissions = metrics.latestSubmissions.map { submission ->
            val questionSet = questionSetService.get(submission.questionSetId)
                ?: error("Question set not found for submission ${submission.id}")
            submission.toBackofficeListItem(questionSet)
        }

        val response = PlatformMetricsResponse(
            totalUsers = metrics.totalUsers,
            todayNewUsers = metrics.todayNewUsers,
            totalEvaluatedSubmissions = metrics.totalEvaluatedSubmissions,
            todayNewEvaluatedSubmissions = metrics.todayNewEvaluatedSubmissions,
            totalIssuedGifts = metrics.totalIssuedGifts,
            latestSubmissions = latestSubmissions
        )

        return ResponseEntity.ok(response)
    }
}

