package com.vn.fivep.creativeplatform.challenge.infrastructure.persistence.repository

import com.vn.fivep.creativeplatform.challenge.domain.model.Submission
import com.vn.fivep.creativeplatform.challenge.domain.repository.SubmissionRepository
import com.vn.fivep.creativeplatform.challenge.infrastructure.persistence.mapper.SubmissionMapper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

@Repository
class SubmissionRepositoryImpl(
    private val submissionR2dbcRepository: SubmissionR2dbcRepository
) : SubmissionRepository {

    @Transactional
    override suspend fun save(s: Submission): Submission {
        val saved = submissionR2dbcRepository.save(
            SubmissionMapper.toEntity(s)
                .also { entity -> entity.updatedAt = Instant.now()}
        )
        return SubmissionMapper.toDomain(saved)
    }

    override suspend fun findById(id: UUID): Submission? =
        submissionR2dbcRepository.findById(id)?.let(SubmissionMapper::toDomain)

    override suspend fun findByIdForUser(id: UUID, userId: String): Submission? =
        submissionR2dbcRepository.findForUser(id, userId)?.let(SubmissionMapper::toDomain)

    override fun findAll(): Flow<Submission> =
        submissionR2dbcRepository.findAllOrdered().map(SubmissionMapper::toDomain)

    override fun findByUser(userId: String): Flow<Submission> =
        submissionR2dbcRepository.findByUser(userId).map(SubmissionMapper::toDomain)

    override fun findByQuestionSet(setId: UUID): Flow<Submission> =
        submissionR2dbcRepository.findBySet(setId).map(SubmissionMapper::toDomain)

    override fun findByUserAndQuestionSet(userId: String, setId: UUID): Flow<Submission> =
        submissionR2dbcRepository.findByUserAndSet(userId, setId).map(SubmissionMapper::toDomain)

    @Transactional
    override suspend fun bindUser(id: UUID, userId: String): Submission? =
        submissionR2dbcRepository.bindUser(id, userId)?.let(SubmissionMapper::toDomain)

    @Transactional
    override suspend fun evaluate(id: UUID, score: Int, feedback: String?): Submission? =
        submissionR2dbcRepository.evaluate(id, score, feedback)?.let(SubmissionMapper::toDomain)

    @Transactional
    override suspend fun delete(id: UUID) {
        submissionR2dbcRepository.hardDelete(id)
    }
}
