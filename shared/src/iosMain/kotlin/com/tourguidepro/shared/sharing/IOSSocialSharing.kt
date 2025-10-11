package com.tourguidepro.shared.sharing

import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIViewController
import platform.Foundation.NSURL
import platform.Foundation.NSString
import platform.Foundation.NSUTF8StringEncoding
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * iOS implementation of SocialSharing
 */
class IOSSocialSharing : SocialSharing {

    override suspend fun share(data: ShareData): Boolean {
        return suspendCancellableCoroutine { continuation ->
            dispatch_async(dispatch_get_main_queue()) {
                val activityItems = mutableListOf<Any>()

                // Add text content
                val text = "${data.description}\n\n${data.url}"
                activityItems.add(text)

                // Add URL
                data.url.let { urlString ->
                    NSURL.URLWithString(urlString)?.let { nsUrl ->
                        activityItems.add(nsUrl)
                    }
                }

                // Create activity view controller
                val activityVC = UIActivityViewController(activityItems, null)

                // Get the current view controller
                val rootVC = UIApplication.sharedApplication.keyWindow?.rootViewController
                rootVC?.presentViewController(activityVC, animated = true, completion = null)

                // Set completion handler
                activityVC.completionWithItemsHandler = { activityType, completed, returnedItems, error ->
                    continuation.resume(completed)
                }
            }
        }
    }

    override suspend fun shareOnPlatform(platform: SharePlatform, data: ShareData): Boolean {
        // For iOS, we use the general share method as UIActivityViewController
        // handles platform-specific sharing automatically
        return share(data)
    }

    override fun isSharingAvailable(): Boolean {
        return true // UIActivityViewController is always available on iOS
    }

    override fun isPlatformAvailable(platform: SharePlatform): Boolean {
        // On iOS, we can't easily check if specific apps are installed
        // UIActivityViewController will handle this automatically
        return true
    }
}
