package com.vn.fivep.creativeplatform.backoffice.application.service

import com.vn.fivep.creativeplatform.challenge.application.service.SubmissionService
import com.vn.fivep.creativeplatform.challenge.domain.model.Submission
import com.vn.fivep.creativeplatform.challenge.domain.model.SubmissionState
import com.vn.fivep.creativeplatform.rewards.domain.repository.IssuedGiftRepository
import com.vn.fivep.creativeplatform.shared.application.service.PlatformUserService
import org.springframework.stereotype.Service
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Service
class PlatformMetricsService(
    private val platformUserService: PlatformUserService,
    private val submissionService: SubmissionService,
    private val issuedGiftRepository: IssuedGiftRepository,
) {

    suspend fun getPlatformMetrics(): PlatformMetrics {
        val userCounter = platformUserService.countUser()
        val startOfToday = startOfToday()

        val totalEvaluatedSubmissions = submissionService.countByState(SubmissionState.EVALUATED)
        val todayEvaluatedSubmissions =
            submissionService.countByStateSince(SubmissionState.EVALUATED, startOfToday)
        val latestEvaluatedSubmissions =
            submissionService.findLatestByState(SubmissionState.EVALUATED, LATEST_SUBMISSION_LIMIT)
        val totalIssuedGifts = issuedGiftRepository.countAll()

        return PlatformMetrics(
            totalUsers = userCounter.totalUser,
            todayNewUsers = userCounter.todayNewUser,
            totalEvaluatedSubmissions = totalEvaluatedSubmissions,
            todayNewEvaluatedSubmissions = todayEvaluatedSubmissions,
            totalIssuedGifts = totalIssuedGifts,
            latestSubmissions = latestEvaluatedSubmissions
        )
    }

    private fun startOfToday(): Instant {
        val zoneId = ZoneId.systemDefault()
        return LocalDate.now(zoneId).atStartOfDay(zoneId).toInstant()
    }

    companion object {
        private const val LATEST_SUBMISSION_LIMIT = 3
    }
}

data class PlatformMetrics(
    val totalUsers: Long,
    val todayNewUsers: Long,
    val totalEvaluatedSubmissions: Long,
    val todayNewEvaluatedSubmissions: Long,
    val totalIssuedGifts: Long,
    val latestSubmissions: List<Submission>,
)

