package com.vn.fivep.creativeplatform.challenge.infrastructure.persistence.repository

import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionSet
import com.vn.fivep.creativeplatform.challenge.domain.repository.QuestionSetRepository
import com.vn.fivep.creativeplatform.challenge.infrastructure.persistence.mapper.QuestionSetMapper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Repository
open class QuestionSetRepositoryImpl(
    private val setRepo: QuestionSetR2DBCRepository,
    private val questionRepo: QuestionR2dbcRepository
) : QuestionSetRepository {

    @Transactional
    override suspend fun save(set: QuestionSet): QuestionSet {
        val savedSet = setRepo.save(QuestionSetMapper.toEntitySet(set))

        val setId = savedSet.id ?: set.id ?: error("Question set ID missing after save")

        val existingQuestions = questionRepo.findBySetId(setId).toList()
        val existingById = existingQuestions
            .mapNotNull { entity -> entity.id?.let { it to entity } }
            .toMap()

        val persistedIds = mutableSetOf<UUID>()

        val qEntities = QuestionSetMapper.toEntityQuestions(setId, set.questions)
        qEntities.forEach { entity ->
            val targetId = entity.id
            val savedQuestion = if (targetId != null && existingById.containsKey(targetId)) {
                val existing = existingById.getValue(targetId)
                questionRepo.save(
                    entity.copy(
                        createdAt = existing.createdAt,
                        updatedAt = existing.updatedAt
                    )
                )
            } else {
                questionRepo.save(entity.copy(id = null))
            }
            savedQuestion.id?.let { persistedIds.add(it) }
        }

        val toDelete = existingById.keys - persistedIds
        toDelete.forEach { questionRepo.deleteById(it) }

        val loadedQuestions = questionRepo.findBySetId(setId).toList()
        return QuestionSetMapper.toDomain(savedSet.copy(id = setId), loadedQuestions)
    }


    override suspend fun findById(id: UUID): QuestionSet? {
        val set = setRepo.findById(id) ?: return null
        val questions = questionRepo.findBySetId(id).toList()
        return QuestionSetMapper.toDomain(set, questions)
    }


    override fun findAll(): Flow<QuestionSet> =
        setRepo.findAll().flatMapConcat { set ->
            val q = flow { emit(questionRepo.findBySetId(set.id!!).toList()) }
            q.map { qs -> QuestionSetMapper.toDomain(set, qs) }
        }



    override suspend fun deleteById(id: UUID) {
        setRepo.deleteById(id)
    }

    override suspend fun findPagedByStatus(status: String?, sort: String, limit: Int, offset: Int): List<QuestionSet> {
        val sets = setRepo.findPagedByStatus(status, sort, limit, offset).toList()
        return sets.map { s ->
            val qs = questionRepo.findBySetId(s.id!!).toList()
            QuestionSetMapper.toDomain(s, qs)
        }
    }


    override suspend fun countByStatus(status: String?): Long =
        setRepo.countByStatus(status)

    override suspend fun findVisiblePublishedPaged(sort: String, limit: Int, offset: Int): List<QuestionSet> {
        val sets = setRepo.findPublishedVisiblePaged(sort, limit, offset).toList()
        return sets.map { s ->
            val qs = questionRepo.findBySetId(s.id!!).toList()
            QuestionSetMapper.toDomain(s, qs)
        }
    }

    override suspend fun countVisiblePublished(): Long =
        setRepo.countPublishedVisible()


    private fun normalizeSort(sort: String): String =
        when (sort) {
            "updatedAt" -> "updated_at"
            "priority"  -> "priority"
            "title"     -> "title"
            else        -> "updated_at"
        }

    override suspend fun findPublishedPageExcludingUser(
        userId: String,
        sort: String,
        limit: Int,
        offset: Int
    ): List<QuestionSet> {
        val sets = setRepo
            .findPublishedPageExcludingUserRaw(userId, sort, limit, offset)

        if (sets.isEmpty()) return emptyList()

        val ids = sets.mapNotNull { it.id }
        val allQuestions = questionRepo.findBySetIds(ids).toList()

        val bySet = allQuestions.groupBy { it.questionSetId }

        return sets.map { set ->
            val qs = bySet[set.id] ?: emptyList()
            QuestionSetMapper.toDomain(set, qs)
        }
    }


    override suspend fun countPublishedExcludingUser(userId: String): Long =
        setRepo.countPublishedExcludingUser(userId)

}
