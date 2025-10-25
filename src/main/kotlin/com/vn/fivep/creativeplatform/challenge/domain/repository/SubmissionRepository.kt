package com.vn.fivep.creativeplatform.challenge.domain.repository

import com.vn.fivep.creativeplatform.challenge.domain.model.Submission
import kotlinx.coroutines.flow.Flow
import java.util.UUID

interface SubmissionRepository {
    suspend fun save(s: Submission): Submission
    suspend fun findById(id: UUID): Submission?
    suspend fun findByIdForUser(id: UUID, userId: String): Submission?
    fun findByUser(userId: String): Flow<Submission>
    fun findByQuestionSet(setId: UUID): Flow<Submission>
    suspend fun bindUser(id: UUID, userId: String): Submission?
    suspend fun evaluate(id: UUID, score: Int, feedback: String?): Submission?
    suspend fun delete(id: UUID)

}