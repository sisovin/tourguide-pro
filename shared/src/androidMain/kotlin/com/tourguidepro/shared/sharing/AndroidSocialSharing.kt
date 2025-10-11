package com.tourguidepro.shared.sharing

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.ContextCompat.startActivity

/**
 * Android implementation of SocialSharing
 */
class AndroidSocialSharing(private val context: Context) : SocialSharing {

    override suspend fun share(data: ShareData): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, data.title)
                putExtra(Intent.EXTRA_TEXT, "${data.description}\n\n${data.url}")
                data.imageUrl?.let { imageUrl ->
                    putExtra(Intent.EXTRA_STREAM, Uri.parse(imageUrl))
                    type = "image/*"
                }
            }

            val chooser = Intent.createChooser(intent, "Share via")
            startActivity(context, chooser, null)
            true
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun shareOnPlatform(platform: SharePlatform, data: ShareData): Boolean {
        return try {
            val intent = when (platform) {
                SharePlatform.TWITTER -> createTwitterIntent(data)
                SharePlatform.FACEBOOK -> createFacebookIntent(data)
                SharePlatform.WHATSAPP -> createWhatsAppIntent(data)
                SharePlatform.TELEGRAM -> createTelegramIntent(data)
                SharePlatform.INSTAGRAM -> createInstagramIntent(data)
                SharePlatform.LINKEDIN -> createLinkedInIntent(data)
                SharePlatform.EMAIL -> createEmailIntent(data)
                SharePlatform.SMS -> createSmsIntent(data)
            }

            intent?.let { startActivity(context, it, null) }
            true
        } catch (e: Exception) {
            false
        }
    }

    override fun isSharingAvailable(): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
            }
            intent.resolveActivity(context.packageManager) != null
        } catch (e: Exception) {
            false
        }
    }

    override fun isPlatformAvailable(platform: SharePlatform): Boolean {
        return when (platform) {
            SharePlatform.TWITTER -> isAppInstalled("com.twitter.android")
            SharePlatform.FACEBOOK -> isAppInstalled("com.facebook.katana")
            SharePlatform.WHATSAPP -> isAppInstalled("com.whatsapp")
            SharePlatform.TELEGRAM -> isAppInstalled("org.telegram.messenger")
            SharePlatform.INSTAGRAM -> isAppInstalled("com.instagram.android")
            SharePlatform.LINKEDIN -> isAppInstalled("com.linkedin.android")
            SharePlatform.EMAIL -> true // Email is always available via intent
            SharePlatform.SMS -> true // SMS is always available via intent
        }
    }

    private fun createTwitterIntent(data: ShareData): Intent? {
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "${data.description} ${data.url}")
            setPackage("com.twitter.android")
        }
    }

    private fun createFacebookIntent(data: ShareData): Intent? {
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "${data.description} ${data.url}")
            setPackage("com.facebook.katana")
        }
    }

    private fun createWhatsAppIntent(data: ShareData): Intent? {
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "${data.description} ${data.url}")
            setPackage("com.whatsapp")
        }
    }

    private fun createTelegramIntent(data: ShareData): Intent? {
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "${data.description} ${data.url}")
            setPackage("org.telegram.messenger")
        }
    }

    private fun createInstagramIntent(data: ShareData): Intent? {
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "${data.description} ${data.url}")
            setPackage("com.instagram.android")
        }
    }

    private fun createLinkedInIntent(data: ShareData): Intent? {
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "${data.description} ${data.url}")
            setPackage("com.linkedin.android")
        }
    }

    private fun createEmailIntent(data: ShareData): Intent {
        return Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:")
            putExtra(Intent.EXTRA_SUBJECT, data.title)
            putExtra(Intent.EXTRA_TEXT, "${data.description}\n\n${data.url}")
        }
    }

    private fun createSmsIntent(data: ShareData): Intent {
        return Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:")
            putExtra("sms_body", "${data.description} ${data.url}")
        }
    }

    private fun isAppInstalled(packageName: String): Boolean {
        return try {
            context.packageManager.getPackageInfo(packageName, 0)
            true
        } catch (e: Exception) {
            false
        }
    }
}
