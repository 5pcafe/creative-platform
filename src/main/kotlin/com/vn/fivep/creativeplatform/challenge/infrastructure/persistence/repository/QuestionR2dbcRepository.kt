package com.vn.fivep.creativeplatform.challenge.infrastructure.persistence.repository

import com.vn.fivep.creativeplatform.challenge.infrastructure.persistence.entity.QuestionEntity
import kotlinx.coroutines.flow.Flow
import org.springframework.data.r2dbc.repository.Query
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import java.util.UUID

interface QuestionR2dbcRepository : CoroutineCrudRepository<QuestionEntity, UUID> {

    @Query("SELECT * FROM questions WHERE question_set_id = :setId ORDER BY position ASC")
    fun findBySetId(setId: UUID): Flow<QuestionEntity>

    @Query("""
    SELECT * FROM questions 
    WHERE question_set_id IN (:setIds)
    ORDER BY question_set_id, position ASC
""")
    fun findBySetIds(setIds: List<UUID>): Flow<QuestionEntity>

    @Query("DELETE FROM questions WHERE question_set_id = :setId")
    suspend fun deleteBySetId(setId: UUID)
}
