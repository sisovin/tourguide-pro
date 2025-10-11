package com.tourguidepro.shared.sharing

/**
 * Social sharing data
 */
data class ShareData(
    val title: String,
    val description: String,
    val url: String,
    val imageUrl: String? = null
)

/**
 * Social sharing platforms
 */
enum class SharePlatform {
    TWITTER,
    FACEBOOK,
    WHATSAPP,
    TELEGRAM,
    INSTAGRAM,
    LINKEDIN,
    EMAIL,
    SMS
}

/**
 * Social sharing interface
 */
interface SocialSharing {
    /**
     * Share content using native sharing
     */
    suspend fun share(data: ShareData): Boolean

    /**
     * Share on specific platform
     */
    suspend fun shareOnPlatform(platform: SharePlatform, data: ShareData): Boolean

    /**
     * Check if sharing is available
     */
    fun isSharingAvailable(): Boolean

    /**
     * Check if specific platform is available
     */
    fun isPlatformAvailable(platform: SharePlatform): Boolean
}

/**
 * Sharing result
 */
sealed class ShareResult {
    object Success : ShareResult()
    data class Error(val message: String) : ShareResult()
    object Cancelled : ShareResult()
}
