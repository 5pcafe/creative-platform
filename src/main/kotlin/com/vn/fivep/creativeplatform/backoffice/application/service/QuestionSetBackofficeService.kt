package com.vn.fivep.creativeplatform.backoffice.application.service

import com.vn.fivep.creativeplatform.backoffice.api.dto.QuestionSetResponse
import com.vn.fivep.creativeplatform.backoffice.api.dto.QuestionSetUpsertRequest
import com.vn.fivep.creativeplatform.backoffice.api.dto.toResponse
import com.vn.fivep.creativeplatform.challenge.application.service.QuestionSetService
import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionSet
import com.vn.fivep.creativeplatform.storage.FileStorageService
import org.springframework.http.codec.multipart.FilePart
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class QuestionSetBackofficeService(
    private val qsService: QuestionSetService,
    private val storage: FileStorageService
) {
    suspend fun create(payload: QuestionSetUpsertRequest, banner: FilePart?): QuestionSetResponse {
        val bannerUrl = banner?.let {
            storage.uploadPart(it, folder = "question-sets/banners", publicRead = true).toString()
        } ?: payload.banner

        val saved = qsService.create(
            QuestionSet(
                id = null,
                title = payload.title,
                description = payload.description,
                objective = payload.objective,
                status = payload.status,
                group = payload.group,
                questions = payload.questions,
                priority = payload.priority,
                banner = bannerUrl,
                hideOnChallenge = payload.hideOnChallenge,
                createdAt = null,
                updatedAt = null
            )
        )
        return saved.toResponse()
    }

    suspend fun update(id: UUID, payload: QuestionSetUpsertRequest, banner: FilePart?): QuestionSetResponse {
        val current = qsService.get(id) ?: error("QuestionSet not found")
        val bannerUrl = banner?.let {
            storage.uploadPart(it, folder = "question-sets/banners", publicRead = true).toString()
        } ?: payload.banner ?: current.banner

        val updated = qsService.update(
            id,
            current.copy(
                title = payload.title,
                description = payload.description,
                objective = payload.objective,
                status = payload.status,
                group = payload.group,
                questions = payload.questions,
                priority = payload.priority,
                banner = bannerUrl,
                hideOnChallenge = payload.hideOnChallenge
            )
        )
        return updated.toResponse()
    }
}
