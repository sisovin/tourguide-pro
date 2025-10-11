/**
 * Upload utilities for multimedia files to S3
 */

export interface UploadResult {
    url: string
    key: string
    fileName: string
    contentType: string
    size: number
}

export interface UploadProgress {
    loaded: number
    total: number
    percentage: number
}

export class UploadError extends Error {
    constructor(
        message: string,
        public readonly fileName: string,
        public readonly code?: string
    ) {
        super(message)
        this.name = 'UploadError'
    }
}

/**
 * Upload a single file to S3 via the backend API
 */
export async function uploadFile(
    file: File,
    onProgress?: (progress: UploadProgress) => void
): Promise<UploadResult> {
    return new Promise((resolve, reject) => {
        const formData = new FormData()
        formData.append('files', file)

        const xhr = new XMLHttpRequest()

        // Set up progress tracking
        if (onProgress) {
            xhr.upload.addEventListener('progress', (event) => {
                if (event.lengthComputable) {
                    const progress: UploadProgress = {
                        loaded: event.loaded,
                        total: event.total,
                        percentage: Math.round((event.loaded / event.total) * 100)
                    }
                    onProgress(progress)
                }
            })
        }

        xhr.addEventListener('load', () => {
            if (xhr.status >= 200 && xhr.status < 300) {
                try {
                    const response = JSON.parse(xhr.responseText)
                    if (response.urls && response.urls.length > 0) {
                        const result: UploadResult = {
                            url: response.urls[0],
                            key: extractKeyFromUrl(response.urls[0]),
                            fileName: file.name,
                            contentType: file.type,
                            size: file.size
                        }
                        resolve(result)
                    } else {
                        reject(new UploadError('Invalid response format', file.name))
                    }
                } catch (error) {
                    reject(new UploadError('Failed to parse response', file.name))
                }
            } else {
                try {
                    const errorResponse = JSON.parse(xhr.responseText)
                    reject(new UploadError(
                        errorResponse.message || 'Upload failed',
                        file.name,
                        errorResponse.code
                    ))
                } catch {
                    reject(new UploadError(`Upload failed with status ${xhr.status}`, file.name))
                }
            }
        })

        xhr.addEventListener('error', () => {
            reject(new UploadError('Network error during upload', file.name))
        })

        xhr.addEventListener('abort', () => {
            reject(new UploadError('Upload was cancelled', file.name))
        })

        // Get auth token
        const token = localStorage.getItem('authToken')
        if (!token) {
            reject(new UploadError('Authentication required', file.name))
            return
        }

        // Configure request
        xhr.open('POST', '/api/upload/multimedia')
        xhr.setRequestHeader('Authorization', `Bearer ${token}`)

        // Send the request
        xhr.send(formData)
    })
}

/**
 * Upload multiple files concurrently with progress tracking
 */
export async function uploadFiles(
    files: File[],
    onProgress?: (fileIndex: number, progress: UploadProgress) => void,
    onFileComplete?: (fileIndex: number, result: UploadResult) => void,
    concurrency: number = 3
): Promise<UploadResult[]> {
    const results: UploadResult[] = []
    const errors: UploadError[] = []

    // Process files in batches to control concurrency
    for (let i = 0; i < files.length; i += concurrency) {
        const batch = files.slice(i, i + concurrency)
        const batchPromises = batch.map((file, batchIndex) => {
            const fileIndex = i + batchIndex
            return uploadFile(
                file,
                onProgress ? (progress) => onProgress(fileIndex, progress) : undefined
            ).then(result => {
                if (onFileComplete) {
                    onFileComplete(fileIndex, result)
                }
                return result
            }).catch(error => {
                errors.push(error)
                return null
            })
        })

        const batchResults = await Promise.all(batchPromises)
        results.push(...batchResults.filter((result): result is UploadResult => result !== null))
    }

    if (errors.length > 0) {
        // If some uploads failed, throw an error with details
        const errorMessages = errors.map(error => `${error.fileName}: ${error.message}`).join('; ')
        throw new Error(`Some uploads failed: ${errorMessages}`)
    }

    return results
}

/**
 * Validate file before upload
 */
export function validateFile(file: File): { valid: boolean; error?: string } {
    // Check file size (max 10MB)
    const maxSize = 10 * 1024 * 1024 // 10MB
    if (file.size > maxSize) {
        return { valid: false, error: 'File size must be less than 10MB' }
    }

    // Check file type
    const validTypes = [
        'image/jpeg', 'image/png', 'image/gif', 'image/webp',
        'video/mp4', 'video/avi', 'video/mov', 'video/quicktime'
    ]

    if (!validTypes.includes(file.type)) {
        return { valid: false, error: 'File type not supported. Only images and videos are allowed.' }
    }

    return { valid: true }
}

/**
 * Validate multiple files
 */
export function validateFiles(files: File[]): { validFiles: File[]; invalidFiles: { file: File; error: string }[] } {
    const validFiles: File[] = []
    const invalidFiles: { file: File; error: string }[] = []

    files.forEach(file => {
        const validation = validateFile(file)
        if (validation.valid) {
            validFiles.push(file)
        } else {
            invalidFiles.push({ file, error: validation.error! })
        }
    })

    return { validFiles, invalidFiles }
}

/**
 * Extract S3 key from URL
 */
function extractKeyFromUrl(url: string): string {
    try {
        const urlObj = new URL(url)
        // Remove the first character if it's a '/'
        return urlObj.pathname.startsWith('/') ? urlObj.pathname.substring(1) : urlObj.pathname
    } catch {
        // Fallback: try to extract from the URL string
        const parts = url.split('/')
        return parts.slice(-2).join('/') // Get last two parts (bucket/key)
    }
}

/**
 * Generate a preview URL for a file (for local preview before upload)
 */
export function createPreviewUrl(file: File): string {
    return URL.createObjectURL(file)
}

/**
 * Clean up a preview URL
 */
export function revokePreviewUrl(url: string): void {
    URL.revokeObjectURL(url)
}

/**
 * Compress an image file before upload
 */
export async function compressImage(
    file: File,
    maxWidth: number = 1920,
    maxHeight: number = 1080,
    quality: number = 0.8
): Promise<File> {
    return new Promise((resolve, reject) => {
        const canvas = document.createElement('canvas')
        const ctx = canvas.getContext('2d')
        const img = new Image()

        img.onload = () => {
            // Calculate new dimensions
            let { width, height } = img

            if (width > maxWidth) {
                height = (height * maxWidth) / width
                width = maxWidth
            }

            if (height > maxHeight) {
                width = (width * maxHeight) / height
                height = maxHeight
            }

            // Set canvas size
            canvas.width = width
            canvas.height = height

            // Draw and compress
            ctx?.drawImage(img, 0, 0, width, height)

            canvas.toBlob(
                (blob) => {
                    if (blob) {
                        const compressedFile = new File([blob], file.name, {
                            type: file.type,
                            lastModified: Date.now()
                        })
                        resolve(compressedFile)
                    } else {
                        reject(new Error('Failed to compress image'))
                    }
                },
                file.type,
                quality
            )
        }

        img.onerror = () => reject(new Error('Failed to load image'))
        img.src = createPreviewUrl(file)
    })
}

/**
 * Get file metadata for display
 */
export function getFileMetadata(file: File): {
    name: string
    size: string
    type: string
    dimensions?: { width: number; height: number }
} {
    const formatFileSize = (bytes: number): string => {
        if (bytes === 0) return '0 Bytes'
        const k = 1024
        const sizes = ['Bytes', 'KB', 'MB', 'GB']
        const i = Math.floor(Math.log(bytes) / Math.log(k))
        return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
    }

    return {
        name: file.name,
        size: formatFileSize(file.size),
        type: file.type || 'Unknown'
    }
}
