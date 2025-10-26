package com.vn.fivep.creativeplatform.storage.gcs.api

import com.vn.fivep.creativeplatform.storage.FileStorageService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.parameters.RequestBody
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.MediaType
import org.springframework.http.codec.multipart.FilePart
import org.springframework.web.bind.annotation.*

data class UploadResponse(
    val url: String,
    val objectName: String? = null,
    val contentType: String? = null,
    val size: Long? = null
)

@RestController
@RequestMapping("/api/uploads")
@Tag(name = "Uploads", description = "Upload file/image to GCS")
class UploadController(
    private val storageService: FileStorageService
) {

    @Operation(
        summary = "Upload a single file",
        requestBody = RequestBody(
            required = true,
            content = [
                Content(
                    mediaType = MediaType.MULTIPART_FORM_DATA_VALUE,
                    schema = Schema(type = "object", requiredProperties = ["file"])
                )
            ]
        )
    )
    @PostMapping(
        consumes = [MediaType.MULTIPART_FORM_DATA_VALUE],
        produces = [MediaType.APPLICATION_JSON_VALUE],
    )
    suspend fun upload(
        @RequestPart("file") file: FilePart,
        @RequestParam(required = false, defaultValue = "uploads") folder: String
    ): UploadResponse {
        val uri = storageService.uploadPart(
            file = file,
            folder = folder,
            publicRead = true
        )

        val objectName = uri.path.trimStart('/')
        val contentType = file.headers().contentType?.toString()

        return UploadResponse(
            url = uri.toString(),
            objectName = objectName,
            contentType = contentType,
            size = null
        )
    }
}
