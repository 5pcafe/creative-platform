package com.vn.fivep.creativeplatform.challenge.application.service

import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionSet
import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionSetStatus
import com.vn.fivep.creativeplatform.challenge.domain.repository.QuestionSetRepository
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.toList
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class QuestionSetService(
    private val repo: QuestionSetRepository
) {
    suspend fun upsert(set: QuestionSet) = repo.save(set)

    suspend fun get(id: UUID) = repo.findById(id)

    suspend fun create(set: QuestionSet): QuestionSet =
        repo.save(set)

    suspend fun update(id: UUID, set: QuestionSet): QuestionSet {
        val current = repo.findById(id) ?: error("QuestionSet not found")
        val toSave = set.copy(id = id, createdAt = current.createdAt)
        return repo.save(toSave)
    }


    suspend fun list(
        page: Int,
        size: Int,
        sort: String,
        status: QuestionSetStatus?
    ): PagedResult<QuestionSet> {
        val offset = page * size
        val statusStr = status?.name
        val items = repo.findPagedByStatus(statusStr, sort, size, offset).toList()
        val total = repo.countByStatus(statusStr)
        return PagedResult(items, total, page, size)
    }



    suspend fun delete(id: UUID) = repo.deleteById(id)

    suspend fun publish(id: UUID) {
        val s = repo.findById(id) ?: error("Not found")
        require(s.status != QuestionSetStatus.ARCHIVED) { "Cannot publish archived set" }
        repo.save(s.copy(status = QuestionSetStatus.PUBLISHED))
    }

    suspend fun listPublished(): Flow<QuestionSet> {
        val base = repo.findAll()
            .filter { it.status == QuestionSetStatus.PUBLISHED }

        return base
    }

    suspend fun listPublishedPaged(
        page: Int,
        size: Int,
        sort: String = "updatedAt"
    ): PagedResult<QuestionSet> {
        val status = QuestionSetStatus.PUBLISHED.name
        val offset = page * size

        val entities = repo.findPagedByStatus(status, sort, size, offset).toList()
        val total = repo.countByStatus(status)

        return PagedResult(
            items = entities,
            total = total,
            page = page,
            size = size
        )
    }

    suspend fun listPublishedPagedExcludingUser(
        page: Int,
        size: Int,
        sort: String,
        userId: String
    ): PagedResult<QuestionSet> {
        val offset = page * size
        val items = repo.findPublishedPageExcludingUser(userId, sort, size, offset)
        val total = repo.countPublishedExcludingUser(userId)
        return PagedResult(items = items, total = total, page = page, size = size)
    }
}
