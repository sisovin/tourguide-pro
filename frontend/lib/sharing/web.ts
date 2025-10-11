import { toast } from 'sonner'

/**
 * Social sharing utilities for web platform
 */
export class WebSocialSharing {
    /**
     * Share tour via native Web Share API or fallback
     */
    static async shareTour(tour: {
        id: string
        title: string
        description: string
        location: string
        imageUrl?: string
    }): Promise<void> {
        const shareData = {
            title: tour.title,
            text: `Check out this amazing tour: ${tour.description}`,
            url: `${window.location.origin}/tours/${tour.id}`
        }

        // Try native Web Share API first
        if (navigator.share && navigator.canShare?.(shareData)) {
            try {
                await navigator.share(shareData)
                toast.success('Tour shared successfully!')
                return
            } catch (error) {
                // User cancelled or error occurred, fall back to clipboard
            }
        }

        // Fallback: Copy to clipboard
        try {
            await navigator.clipboard.writeText(shareData.url)
            toast.success('Tour link copied to clipboard!')
        } catch (error) {
            // Final fallback: show share dialog
            this.showShareDialog(shareData)
        }
    }

    /**
     * Share on specific social platforms
     */
    static shareOnPlatform(platform: 'twitter' | 'facebook' | 'whatsapp' | 'telegram', tour: {
        id: string
        title: string
        description: string
    }): void {
        const url = encodeURIComponent(`${window.location.origin}/tours/${tour.id}`)
        const text = encodeURIComponent(`Check out this amazing tour: ${tour.title}`)

        let shareUrl = ''

        switch (platform) {
            case 'twitter':
                shareUrl = `https://twitter.com/intent/tweet?text=${text}&url=${url}`
                break
            case 'facebook':
                shareUrl = `https://www.facebook.com/sharer/sharer.php?u=${url}`
                break
            case 'whatsapp':
                shareUrl = `https://wa.me/?text=${text}%20${url}`
                break
            case 'telegram':
                shareUrl = `https://t.me/share/url?url=${url}&text=${text}`
                break
        }

        if (shareUrl) {
            window.open(shareUrl, '_blank', 'width=600,height=400')
        }
    }

    /**
     * Show custom share dialog as fallback
     */
    private static showShareDialog(shareData: { title: string; text: string; url: string }): void {
        const dialog = document.createElement('div')
        dialog.innerHTML = `
      <div class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
        <div class="bg-white rounded-lg p-6 max-w-md w-full mx-4">
          <h3 class="text-lg font-semibold mb-4">Share Tour</h3>
          <div class="space-y-3">
            <button class="share-btn w-full text-left p-3 rounded border hover:bg-gray-50" data-platform="twitter">
              🐦 Share on Twitter
            </button>
            <button class="share-btn w-full text-left p-3 rounded border hover:bg-gray-50" data-platform="facebook">
              📘 Share on Facebook
            </button>
            <button class="share-btn w-full text-left p-3 rounded border hover:bg-gray-50" data-platform="whatsapp">
              💬 Share on WhatsApp
            </button>
            <button class="share-btn w-full text-left p-3 rounded border hover:bg-gray-50" data-platform="telegram">
              ✈️ Share on Telegram
            </button>
            <button class="copy-link-btn w-full text-left p-3 rounded border hover:bg-gray-50">
              🔗 Copy Link
            </button>
          </div>
          <button class="close-dialog mt-4 w-full bg-gray-200 text-gray-800 py-2 rounded hover:bg-gray-300">
            Close
          </button>
        </div>
      </div>
    `

        document.body.appendChild(dialog)

        // Add event listeners
        dialog.querySelectorAll('.share-btn').forEach(btn => {
            btn.addEventListener('click', (e) => {
                const target = e.target as HTMLElement
                const platform = target.dataset.platform as 'twitter' | 'facebook' | 'whatsapp' | 'telegram'
                this.shareOnPlatform(platform, { id: 'temp', title: shareData.title, description: shareData.text })
                document.body.removeChild(dialog)
            })
        })

        dialog.querySelector('.copy-link-btn')?.addEventListener('click', async () => {
            try {
                await navigator.clipboard.writeText(shareData.url)
                toast.success('Link copied to clipboard!')
            } catch (error) {
                toast.error('Failed to copy link')
            }
            document.body.removeChild(dialog)
        })

        dialog.querySelector('.close-dialog')?.addEventListener('click', () => {
            document.body.removeChild(dialog)
        })
    }
}
