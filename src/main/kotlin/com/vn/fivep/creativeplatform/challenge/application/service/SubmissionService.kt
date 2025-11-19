package com.vn.fivep.creativeplatform.challenge.application.service

import com.vn.fivep.creativeplatform.challenge.domain.event.SubmissionStarted
import com.vn.fivep.creativeplatform.challenge.domain.event.SubmissionSubmitted
import com.vn.fivep.creativeplatform.challenge.domain.model.Answer
import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionSetStatus
import com.vn.fivep.creativeplatform.challenge.domain.model.Submission
import com.vn.fivep.creativeplatform.challenge.domain.model.SubmissionState
import com.vn.fivep.creativeplatform.challenge.domain.repository.QuestionSetRepository
import com.vn.fivep.creativeplatform.challenge.domain.repository.SubmissionRepository
import com.vn.fivep.creativeplatform.challenge.domain.service.AnswerValidationService
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import kotlinx.coroutines.flow.Flow
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID
import org.slf4j.LoggerFactory

@Service
class SubmissionService(
    private val submissionRepository: SubmissionRepository,
    private val questionSetRepository: QuestionSetRepository,
    private val evaluationAppService: EvaluationAppService,
    private val publisher: ApplicationEventPublisher,
) {

    private val logger = LoggerFactory.getLogger(this::class.java)

    @Transactional
    suspend fun start(userId: String?, setId: UUID): Submission {
        val set = questionSetRepository.findById(setId) ?: error("QuestionSet not found")
        require(set.status == QuestionSetStatus.PUBLISHED) { "QuestionSet not published" }
        val submission = Submission(
            userId = userId,
            questionSetId = setId,
            startedAt = Instant.now()
        )
        val saved = submissionRepository.save(submission)
        publisher.publishEvent(
            SubmissionStarted(
                saved.id ?: error("Submission id missing after save"),
                userId,
                setId,
                saved.startedAt
            )
        )
        return saved
    }

    @Transactional
    suspend fun submit(attemptId: UUID, answers: List<Answer>) {
        val submission = submissionRepository.findById(attemptId) ?: error("Attempt not found")
        val questionSet = questionSetRepository.findById(submission.questionSetId)
            ?: error("Question set not found")

        AnswerValidationService.validate(questionSet, answers)

        val updated = submission.submit(answers, Instant.now())
        val saved = submissionRepository.save(updated)

        publisher.publishEvent(
            SubmissionSubmitted(
                saved.id ?: attemptId,
                saved.userId,
                saved.questionSetId,
                answers,
                saved.submittedAt ?: error("Missing submittedAt")
            )
        )

        evaluationAppService.evaluate(
            attemptId,
            questionSet.id ?: error("Question set id missing"),
            answers
        )
    }

    suspend fun getById(attemptId: UUID): Submission =
        submissionRepository.findById(attemptId) ?: error("Attempt not found")

    suspend fun getByIdForUser(attemptId: UUID, userId: String): Submission =
        submissionRepository.findByIdForUser(attemptId, userId) ?: error("Attempt not found for user")

    @Transactional
    suspend fun assignUserAndAwardIfReady(attemptId: UUID, userId: String): Submission {
        val existing = submissionRepository.findById(attemptId) ?: error("Attempt not found")
        val bound = if (existing.userId == null) {
            submissionRepository.bindUser(attemptId, userId) ?: error("Bind failed")
        } else existing

        return bound
    }

    fun getUserSubmissions(userId: String): Flow<Submission> {
        logger.info("Fetching submissions for user: $userId")
        return submissionRepository.findByUser(userId)
    }

    fun getSubmissionsByQuestionSet(questionSetId: UUID): Flow<Submission> {
        logger.info("Fetching submissions for question set: $questionSetId")
        return submissionRepository.findByQuestionSet(questionSetId)
    }

    fun getSubmissions(userId: String?, questionSetId: UUID?): Flow<Submission> {
        logger.info("Fetching submissions with filters userId={}, questionSetId={}", userId, questionSetId)
        return when {
            userId != null && questionSetId != null ->
                submissionRepository.findByUserAndQuestionSet(userId, questionSetId)
            userId != null ->
                submissionRepository.findByUser(userId)
            questionSetId != null ->
                submissionRepository.findByQuestionSet(questionSetId)
            else ->
                submissionRepository.findAll()
        }
    }

    suspend fun getSubmissionsPaged(
        userId: String?,
        questionSetId: UUID?,
        page: Int,
        size: Int
    ): PagedResult<Submission> {
        val offset = page * size
        val (items, total) = when {
            userId != null && questionSetId != null ->
                submissionRepository.findByUserAndQuestionSetPaged(userId, questionSetId, size, offset) to
                    submissionRepository.countByUserAndQuestionSet(userId, questionSetId)
            userId != null ->
                submissionRepository.findByUserPaged(userId, size, offset) to submissionRepository.countByUser(userId)
            questionSetId != null ->
                submissionRepository.findByQuestionSetPaged(questionSetId, size, offset) to
                    submissionRepository.countByQuestionSet(questionSetId)
            else ->
                submissionRepository.findAllPaged(size, offset) to submissionRepository.countAll()
        }

        return PagedResult(
            items = items,
            total = total,
            page = page,
            size = size
        )
    }

    suspend fun countByState(state: SubmissionState): Long =
        submissionRepository.countByState(state)

    suspend fun countByStateSince(state: SubmissionState, since: Instant): Long =
        submissionRepository.countByStateSince(state, since)

    suspend fun findLatestByState(state: SubmissionState, limit: Int): List<Submission> =
        submissionRepository.findLatestByState(state, limit)
}
