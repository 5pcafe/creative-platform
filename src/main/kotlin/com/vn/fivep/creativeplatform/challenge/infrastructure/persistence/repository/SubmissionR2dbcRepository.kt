package com.vn.fivep.creativeplatform.challenge.infrastructure.persistence.repository

import com.vn.fivep.creativeplatform.challenge.infrastructure.persistence.entity.SubmissionEntity
import kotlinx.coroutines.flow.Flow
import org.springframework.data.r2dbc.repository.Query
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import java.util.UUID

interface SubmissionR2dbcRepository : CoroutineCrudRepository<SubmissionEntity, UUID> {

    @Query("select * from submissions order by created_at desc")
    fun findAllOrdered(): Flow<SubmissionEntity>

    @Query("select * from submissions where id = :id and user_id = :userId")
    suspend fun findForUser(id: UUID, userId: String): SubmissionEntity?

    @Query("select * from submissions where user_id = :userId order by created_at desc")
    fun findByUser(userId: String): Flow<SubmissionEntity>

    @Query("select * from submissions where question_set_id = :setId order by created_at desc")
    fun findBySet(setId: UUID): Flow<SubmissionEntity>

    @Query("select * from submissions where user_id = :userId and question_set_id = :setId order by created_at desc")
    fun findByUserAndSet(userId: String, setId: UUID): Flow<SubmissionEntity>

    @Query("""
        update submissions 
        set user_id = :userId 
        where id = :id 
        returning *
    """)
    suspend fun bindUser(id: UUID, userId: String): SubmissionEntity?

    @Query("""
        update submissions 
        set score = :score, 
            feedback = :feedback, 
            state = 'EVALUATED', 
            evaluated_at = now() 
        where id = :id 
        returning *
    """)
    suspend fun evaluate(id: UUID, score: Int, feedback: String?): SubmissionEntity?

    @Query("delete from submissions where id = :id")
    suspend fun hardDelete(id: UUID)
}
