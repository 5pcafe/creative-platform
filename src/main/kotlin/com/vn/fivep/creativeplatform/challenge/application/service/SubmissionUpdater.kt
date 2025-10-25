package com.vn.fivep.creativeplatform.challenge.application.service

import com.vn.fivep.creativeplatform.challenge.domain.event.SubmissionEvaluated
import com.vn.fivep.creativeplatform.challenge.domain.repository.SubmissionRepository
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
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
        publisher.publishEvent(
            SubmissionEvaluated(
                attemptId,
                submission.userId,
                submission.questionSetId,
                score,
                feedback,
                saved.evaluatedAt ?: error("Evaluation timestamp missing")
            )
        )
    }
}
