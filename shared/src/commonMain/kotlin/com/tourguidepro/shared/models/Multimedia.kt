package com.tourguidepro.shared.models

import kotlinx.serialization.Serializable

/**
 * Type of multimedia content
 */
@Serializable
enum class MultimediaType {
    IMAGE,
    VIDEO
}

/**
 * Multimedia item for upload
 */
@Serializable
data class MultimediaItem(
    val data: ByteArray,
    val fileName: String,
    val contentType: String,
    val type: MultimediaType
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (this::class != other?.let { it::class }) return false

        other as MultimediaItem

        if (!data.contentEquals(other.data)) return false
        if (fileName != other.fileName) return false
        if (contentType != other.contentType) return false
        if (type != other.type) return false

        return true
    }

    override fun hashCode(): Int {
        var result = data.contentHashCode()
        result = 31 * result + fileName.hashCode()
        result = 31 * result + contentType.hashCode()
        result = 31 * result + type.hashCode()
        return result
    }
}

/**
 * Multimedia metadata for display
 */
@Serializable
data class MultimediaMetadata(
    val url: String,
    val fileName: String,
    val contentType: String,
    val size: Long,
    val type: MultimediaType,
    val width: Int? = null,
    val height: Int? = null,
    val duration: Double? = null,
    val uploadedAt: String
)
