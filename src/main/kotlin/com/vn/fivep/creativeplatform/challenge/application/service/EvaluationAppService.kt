package com.vn.fivep.creativeplatform.challenge.application.service

import com.vn.fivep.creativeplatform.challenge.domain.model.Answer
import com.vn.fivep.creativeplatform.challenge.domain.repository.QuestionSetRepository
import com.vn.fivep.creativeplatform.challenge.domain.service.ContentEvaluator
import com.vn.fivep.creativeplatform.challenge.domain.service.EvaluationPolicy
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class EvaluationAppService(
    private val sets: QuestionSetRepository,
    private val evaluator: ContentEvaluator,
    private val updater: SubmissionUpdater
) {

    private val logger = LoggerFactory.getLogger(this::class.java)

    suspend fun evaluate(attemptId: UUID, questionSetId: UUID, answers: List<Answer>) {
        val questionSet = sets.findById(questionSetId) ?: error("Question set not found")
        val evaluation = evaluator.evaluate(questionSet, answers)
        val clampedPoints = EvaluationPolicy.clamp(evaluation.membershipPoints, questionSet.objective)
        updater.markEvaluated(attemptId, clampedPoints, evaluation.feedback)
        logger.info(
            "Submission {} evaluated for question set {} with {} points",
            attemptId,
            questionSetId,
            clampedPoints
        )
    }
}
