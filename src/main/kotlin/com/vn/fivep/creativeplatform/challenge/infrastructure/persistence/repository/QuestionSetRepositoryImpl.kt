package com.vn.fivep.creativeplatform.challenge.infrastructure.persistence.repository

import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionSet
import com.vn.fivep.creativeplatform.challenge.domain.repository.QuestionSetRepository
import com.vn.fivep.creativeplatform.challenge.infrastructure.persistence.entity.QuestionSetEntity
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





    override suspend fun findByIds(ids: Collection<UUID>): List<QuestionSet> =
        if (ids.isEmpty()) emptyList() else withQuestions(setRepo.findAllById(ids).toList())

    /** Attaches questions to a page of sets with a single query (avoids one query per set). */
    private suspend fun withQuestions(sets: List<QuestionSetEntity>): List<QuestionSet> {
        if (sets.isEmpty()) return emptyList()
        val bySet = questionRepo.findBySetIds(sets.mapNotNull { it.id }).toList().groupBy { it.questionSetId }
        return sets.map { QuestionSetMapper.toDomain(it, bySet[it.id].orEmpty()) }
    }

    override suspend fun deleteById(id: UUID) {
        setRepo.deleteById(id)
    }

    override suspend fun findPagedByStatus(status: String?, sort: String, limit: Int, offset: Int): List<QuestionSet> {
        return withQuestions(setRepo.findPagedByStatus(status, sort, limit, offset).toList())
    }


    override suspend fun countByStatus(status: String?): Long =
        setRepo.countByStatus(status)

    override suspend fun findVisiblePublishedPaged(sort: String, limit: Int, offset: Int): List<QuestionSet> {
        return withQuestions(setRepo.findPublishedVisiblePaged(sort, limit, offset).toList())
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
        return withQuestions(setRepo.findPublishedPageExcludingUserRaw(userId, sort, limit, offset))
    }


    override suspend fun countPublishedExcludingUser(userId: String): Long =
        setRepo.countPublishedExcludingUser(userId)

}
