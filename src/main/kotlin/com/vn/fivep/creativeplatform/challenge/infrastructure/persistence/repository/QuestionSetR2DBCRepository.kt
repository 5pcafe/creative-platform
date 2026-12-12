package com.vn.fivep.creativeplatform.challenge.infrastructure.persistence.repository

import com.vn.fivep.creativeplatform.challenge.infrastructure.persistence.entity.QuestionSetEntity
import kotlinx.coroutines.flow.Flow
import org.springframework.data.r2dbc.repository.Query
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import java.util.UUID

interface QuestionSetR2DBCRepository : CoroutineCrudRepository<QuestionSetEntity, UUID> {
    @Query("""
        SELECT * FROM question_sets 
        WHERE (:status IS NULL OR status = :status)
        ORDER BY 
            CASE WHEN :sort = 'priority' THEN priority END DESC,
            CASE WHEN :sort = 'createdAt' THEN created_at END DESC,
            CASE WHEN :sort = 'updatedAt' THEN updated_at END DESC,
            CASE WHEN :sort = 'title' THEN title END ASC,
            updated_at DESC
        LIMIT :limit OFFSET :offset
    """)
    fun findPagedByStatus(
        status: String?,
        sort: String,
        limit: Int,
        offset: Int
    ): Flow<QuestionSetEntity>

    @Query("""
        SELECT COUNT(*) FROM question_sets 
        WHERE (:status IS NULL OR status = :status)
    """)
    suspend fun countByStatus(status: String?): Long

    @Query("""
        SELECT * FROM question_sets
        WHERE status = 'PUBLISHED'
          AND hide_on_challenge = FALSE
        ORDER BY 
            CASE WHEN :sort = 'priority'  THEN priority   END DESC,
            CASE WHEN :sort = 'createdAt' THEN created_at END DESC,
            CASE WHEN :sort = 'updatedAt' THEN updated_at END DESC,
            CASE WHEN :sort = 'title'     THEN title      END ASC,
            updated_at DESC
        LIMIT :limit OFFSET :offset
    """)
    fun findPublishedVisiblePaged(
        sort: String,
        limit: Int,
        offset: Int
    ): Flow<QuestionSetEntity>

    @Query("""
        SELECT COUNT(*) FROM question_sets
        WHERE status = 'PUBLISHED'
          AND hide_on_challenge = FALSE
    """)
    suspend fun countPublishedVisible(): Long

    @Query("""
    SELECT * FROM question_sets
    WHERE status = 'PUBLISHED'
      AND hide_on_challenge = FALSE
      AND NOT EXISTS (
        SELECT 1 FROM submissions s
        WHERE s.question_set_id = question_sets.id
          AND s.user_id = :userId
          AND s.state = 'EVALUATED'
      )
    ORDER BY 
        CASE WHEN :sort = 'priority'  THEN priority   END DESC,
        CASE WHEN :sort = 'createdAt' THEN created_at END DESC,
        CASE WHEN :sort = 'updatedAt' THEN updated_at END DESC,
        CASE WHEN :sort = 'title'     THEN title      END ASC,
        updated_at DESC
    LIMIT :limit OFFSET :offset
""")
    suspend fun findPublishedPageExcludingUserRaw(
        userId: String,
        sort: String,
        limit: Int,
        offset: Int,
    ): List<QuestionSetEntity>

    @Query("""
    SELECT COUNT(*) FROM question_sets
    WHERE status = 'PUBLISHED'
      AND hide_on_challenge = FALSE
      AND NOT EXISTS (
        SELECT 1 FROM submissions s
        WHERE s.question_set_id = question_sets.id
          AND s.user_id = :userId
          AND s.state = 'EVALUATED'
      )
""")
    suspend fun countPublishedExcludingUser(userId: String): Long
}
