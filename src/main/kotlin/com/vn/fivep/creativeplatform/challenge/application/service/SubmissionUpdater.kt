package com.vn.fivep.creativeplatform.challenge.application.service

import com.vn.fivep.creativeplatform.challenge.domain.repository.SubmissionRepository
import com.vn.fivep.creativeplatform.membership.domain.event.PointsEarnRequested
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

@Component
class SubmissionUpdater(
    private val repo: SubmissionRepository,
    private val publisher: ApplicationEventPublisher
) {

    @Transactional
    suspend fun markEvaluated(attemptId: UUID, score: Int, feedback: String) {
        val submission = repo.findById(attemptId) ?: error("Submission not found")
        val updated = submission.markEvaluated(score, feedback)
        val saved = repo.save(updated)
        EvaluationResultCache.put(attemptId, EvaluationResultCache.Result(score, feedback))

        val userId = saved.userId
        if (!userId.isNullOrBlank() && score > 0) {
            val submissionCount = repo.countByUserAndQuestionSet(userId, saved.questionSetId)
            if (submissionCount == 1L) {
                val occurredAt = saved.evaluatedAt ?: Instant.now()
                publisher.publishEvent(
                    PointsEarnRequested(
                        userId = userId,
                        points = score,
                        reason = CHALLENGE_EVALUATION_REASON,
                        occurredAt = occurredAt,
                        correlationId = saved.id ?: attemptId
                    )
                )
            }
        }
    }

    private companion object {
        const val CHALLENGE_EVALUATION_REASON = "CHALLENGE_EVALUATION"
    }
}
