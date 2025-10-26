package com.vn.fivep.creativeplatform.storage

import org.springframework.http.codec.multipart.FilePart
import java.net.URI

interface FileStorageService {
    suspend fun uploadPart(
        file: FilePart,
        folder: String,
        publicRead: Boolean = true
    ): URI

    suspend fun uploadBytes(
        fileName: String,
        content: ByteArray,
        folder: String,
        contentType: String? = null,
        publicRead: Boolean = true
    ): URI
}
