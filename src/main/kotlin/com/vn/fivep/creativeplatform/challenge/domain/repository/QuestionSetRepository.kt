package com.vn.fivep.creativeplatform.challenge.domain.repository

import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionSet
import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionSetStatus
import kotlinx.coroutines.flow.Flow
import java.util.UUID

interface QuestionSetRepository {
    suspend fun save(set: QuestionSet): QuestionSet
    suspend fun findById(id: UUID): QuestionSet?
    suspend fun findByIds(ids: Collection<UUID>): List<QuestionSet>
    suspend fun deleteById(id: UUID)

    suspend fun findPagedByStatus(
        status: String?,
        sort: String,
        limit: Int,
        offset: Int
    ): List<QuestionSet>

    suspend fun countByStatus(status: String?): Long

    suspend fun findVisiblePublishedPaged(
        sort: String,
        limit: Int,
        offset: Int
    ): List<QuestionSet>

    suspend fun countVisiblePublished(): Long

    suspend fun findPublishedPageExcludingUser(userId: String, sort: String, limit: Int, offset: Int): List<QuestionSet>

    suspend fun countPublishedExcludingUser(userId: String): Long
}
