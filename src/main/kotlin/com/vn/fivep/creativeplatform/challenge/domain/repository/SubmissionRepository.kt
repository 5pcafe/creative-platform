package com.vn.fivep.creativeplatform.challenge.domain.repository

import com.vn.fivep.creativeplatform.challenge.domain.model.Submission
import com.vn.fivep.creativeplatform.challenge.domain.model.SubmissionState
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.util.UUID

interface SubmissionRepository {
    suspend fun save(s: Submission): Submission
    suspend fun findById(id: UUID): Submission?
    suspend fun findByIdForUser(id: UUID, userId: String): Submission?
    fun findAll(): Flow<Submission>
    fun findByUser(userId: String): Flow<Submission>
    fun findByQuestionSet(setId: UUID): Flow<Submission>
    fun findByUserAndQuestionSet(userId: String, setId: UUID): Flow<Submission>
    suspend fun findAllPaged(limit: Int, offset: Int): List<Submission>
    suspend fun countAll(): Long
    suspend fun findByUserPaged(userId: String, limit: Int, offset: Int): List<Submission>
    suspend fun countByUser(userId: String): Long
    suspend fun findByQuestionSetPaged(setId: UUID, limit: Int, offset: Int): List<Submission>
    suspend fun countByQuestionSet(setId: UUID): Long
    suspend fun findByUserAndQuestionSetPaged(userId: String, setId: UUID, limit: Int, offset: Int): List<Submission>
    suspend fun countByUserAndQuestionSet(userId: String, setId: UUID): Long
    suspend fun countByState(state: SubmissionState): Long
    suspend fun countByStateSince(state: SubmissionState, since: Instant): Long
    suspend fun findLatestByState(state: SubmissionState, limit: Int): List<Submission>
    suspend fun bindUser(id: UUID, userId: String): Submission?
    suspend fun evaluate(id: UUID, score: Int, feedback: String?): Submission?
    suspend fun delete(id: UUID)
}
