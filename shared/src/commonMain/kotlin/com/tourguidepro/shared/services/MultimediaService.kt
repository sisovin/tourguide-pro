package com.tourguidepro.shared.services

import com.tourguidepro.shared.models.MultimediaItem
import com.tourguidepro.shared.models.MultimediaType
import kotlinx.datetime.Clock

/**
 * Shared interface for multimedia handling across platforms
 */
interface MultimediaService {

    /**
     * Upload a multimedia file
     * @param data The file data as bytes
     * @param fileName Original file name
     * @param contentType MIME type
     * @param type Type of multimedia (IMAGE or VIDEO)
     * @return Upload result with URL and metadata
     */
    suspend fun uploadMultimedia(
        data: ByteArray,
        fileName: String,
        contentType: String,
        type: MultimediaType
    ): MultimediaUploadResult

    /**
     * Upload multiple multimedia files
     * @param items List of multimedia items to upload
     * @param onProgress Optional progress callback
     * @return List of upload results
     */
    suspend fun uploadMultipleMultimedia(
        items: List<MultimediaItem>,
        onProgress: ((Int, Int) -> Unit)? = null
    ): List<MultimediaUploadResult>

    /**
     * Download multimedia file
     * @param url The URL to download from
     * @return File data as bytes
     */
    suspend fun downloadMultimedia(url: String): ByteArray

    /**
     * Delete multimedia file
     * @param url The URL to delete
     * @return Success status
     */
    suspend fun deleteMultimedia(url: String): Boolean

    /**
     * Validate multimedia file
     * @param data File data
     * @param fileName File name
     * @param contentType MIME type
     * @return Validation result
     */
    fun validateMultimedia(
        data: ByteArray,
        fileName: String,
        contentType: String
    ): MultimediaValidationResult

    /**
     * Get multimedia metadata
     * @param data File data
     * @param fileName File name
     * @return Metadata information
     */
    fun getMultimediaMetadata(
        data: ByteArray,
        fileName: String
    ): MultimediaMetadata
}

/**
 * Result of a multimedia upload operation
 */
data class MultimediaUploadResult(
    val url: String,
    val key: String,
    val fileName: String,
    val contentType: String,
    val size: Long,
    val type: MultimediaType,
    val uploadedAt: String = Clock.System.now().toString()
)

/**
 * Result of multimedia validation
 */
data class MultimediaValidationResult(
    val isValid: Boolean,
    val errorMessage: String? = null,
    val suggestedType: MultimediaType? = null
)

/**
 * Multimedia metadata
 */
data class MultimediaMetadata(
    val fileName: String,
    val size: Long,
    val contentType: String,
    val type: MultimediaType,
    val dimensions: ImageDimensions? = null,
    val duration: Double? = null // For videos, in seconds
)

/**
 * Image dimensions
 */
data class ImageDimensions(
    val width: Int,
    val height: Int
)

/**
 * Default implementation of MultimediaService
 * This provides common validation and utility functions
 */
abstract class BaseMultimediaService : MultimediaService {

    override fun validateMultimedia(
        data: ByteArray,
        fileName: String,
        contentType: String
    ): MultimediaValidationResult {
        // Check file size (max 10MB)
        val maxSize = 10 * 1024 * 1024L // 10MB
        if (data.size > maxSize) {
            return MultimediaValidationResult(
                isValid = false,
                errorMessage = "File size must be less than 10MB"
            )
        }

        // Check content type
        val imageTypes = listOf(
            "image/jpeg", "image/png", "image/gif", "image/webp"
        )
        val videoTypes = listOf(
            "video/mp4", "video/avi", "video/mov", "video/quicktime"
        )

        val type = when {
            contentType in imageTypes -> MultimediaType.IMAGE
            contentType in videoTypes -> MultimediaType.VIDEO
            else -> return MultimediaValidationResult(
                isValid = false,
                errorMessage = "Unsupported file type. Only images and videos are allowed."
            )
        }

        return MultimediaValidationResult(
            isValid = true,
            suggestedType = type
        )
    }

    override fun getMultimediaMetadata(
        data: ByteArray,
        fileName: String
    ): MultimediaMetadata {
        val contentType = getContentTypeFromFileName(fileName)
        val type = if (contentType.startsWith("image/")) MultimediaType.IMAGE else MultimediaType.VIDEO

        return MultimediaMetadata(
            fileName = fileName,
            size = data.size.toLong(),
            contentType = contentType,
            type = type
        )
    }

    /**
     * Extract content type from file extension
     */
    private fun getContentTypeFromFileName(fileName: String): String {
        val extension = fileName.substringAfterLast(".", "").lowercase()

        return when (extension) {
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "gif" -> "image/gif"
            "webp" -> "image/webp"
            "mp4" -> "video/mp4"
            "avi" -> "video/avi"
            "mov" -> "video/mov"
            "quicktime" -> "video/quicktime"
            else -> "application/octet-stream"
        }
    }

    /**
     * Generate a unique key for S3 storage
     */
    protected fun generateUniqueKey(fileName: String, userId: String): String {
        val timestamp = Clock.System.now().toEpochMilliseconds()
        val extension = fileName.substringAfterLast(".", "")
        return "multimedia/$userId/${timestamp}_$fileName"
    }

    /**
     * Extract S3 key from URL
     */
    protected fun extractKeyFromUrl(url: String): String {
        // Simple extraction - in real implementation, parse the URL properly
        val parts = url.split("/")
        return if (parts.size >= 2) {
            "${parts[parts.size - 2]}/${parts[parts.size - 1]}"
        } else {
            url
        }
    }
}
