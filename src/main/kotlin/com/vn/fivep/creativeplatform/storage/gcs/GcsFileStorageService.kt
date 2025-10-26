package com.vn.fivep.creativeplatform.storage.gcs

import com.google.cloud.storage.Acl
import com.google.cloud.storage.BlobId
import com.google.cloud.storage.BlobInfo
import com.google.cloud.storage.Storage
import com.vn.fivep.creativeplatform.storage.FileStorageService
import kotlinx.coroutines.reactive.awaitSingle
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.io.buffer.DataBufferUtils
import org.springframework.http.MediaType
import org.springframework.http.codec.multipart.FilePart
import org.springframework.stereotype.Service
import java.net.URI
import java.util.UUID

@Service
class GcsFileStorageService(
    private val storage: Storage,
    @Value("\${spring.application.storage.gcs.bucket}")
    private val bucket: String,
    @Value("\${spring.application.storage.gcs.public-base-url}")
    private val publicHost: String,
    @Value("\${spring.application.storage.gcs.default-folder}")
    private val defaultFolder: String
) : FileStorageService {

    override suspend fun uploadPart(
        file: FilePart,
        folder: String,
        publicRead: Boolean
    ): URI {
        val bytes = DataBufferUtils.join(file.content()).map { buf ->
            val arr = ByteArray(buf.readableByteCount())
            buf.read(arr)
            DataBufferUtils.release(buf)
            arr
        }.awaitSingle()

        val contentType = file.headers().contentType?.toString() ?: guessContentType(file.filename())
        val key = buildKey(folder, file.filename())
        return putObject(key, bytes, contentType, publicRead)
    }

    override suspend fun uploadBytes(
        fileName: String,
        content: ByteArray,
        folder: String,
        contentType: String?,
        publicRead: Boolean
    ): URI {
        val key = buildKey(folder, fileName)
        val ct = contentType ?: guessContentType(fileName)
        return putObject(key, content, ct, publicRead)
    }

    private fun putObject(key: String, bytes: ByteArray, contentType: String, publicRead: Boolean): URI {
        val blobId = BlobId.of(bucket, key)
        val builder = BlobInfo.newBuilder(blobId).setContentType(contentType)
        if (publicRead) builder.setAcl(listOf(Acl.of(Acl.User.ofAllUsers(), Acl.Role.READER)))
        val blob = storage.create(builder.build(), bytes)

        return URI.create("https://storage.googleapis.com/$bucket/$key")
    }

    private fun buildKey(folder: String, originalName: String): String {
        val ext = originalName.substringAfterLast('.', "").lowercase()
        val suffix = if (ext.isBlank()) "" else ".$ext"
        return "${folder.trimEnd('/')}/${UUID.randomUUID()}-${
            System.currentTimeMillis()
        }$suffix"
    }

    private fun guessContentType(filename: String): String {
        return when (filename.substringAfterLast('.', "").lowercase()) {
            "png" -> MediaType.IMAGE_PNG_VALUE
            "jpg", "jpeg" -> MediaType.IMAGE_JPEG_VALUE
            "webp" -> "image/webp"
            "gif" -> "image/gif"
            "pdf" -> "application/pdf"
            "mp4" -> "video/mp4"
            else -> MediaType.APPLICATION_OCTET_STREAM_VALUE
        }
    }

}