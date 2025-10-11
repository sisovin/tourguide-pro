'use client'

import { useState } from 'react'
import { useRouter } from 'next/navigation'
import { ArrowLeft, Upload, X, MapPin, Clock, Users, DollarSign } from 'lucide-react'
import Link from 'next/link'

interface TourFormData {
    title: string
    description: string
    location: string
    latitude: number
    longitude: number
    price: number
    duration: number
    maxParticipants: number
    multimedia: File[]
}

export default function CreateTour() {
    const router = useRouter()
    const [loading, setLoading] = useState(false)
    const [error, setError] = useState<string | null>(null)
    const [formData, setFormData] = useState<TourFormData>({
        title: '',
        description: '',
        location: '',
        latitude: 0,
        longitude: 0,
        price: 0,
        duration: 1,
        maxParticipants: 1,
        multimedia: []
    })

    const handleInputChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
        const { name, value } = e.target
        setFormData(prev => ({
            ...prev,
            [name]: name === 'price' || name === 'duration' || name === 'maxParticipants' || name === 'latitude' || name === 'longitude'
                ? parseFloat(value) || 0
                : value
        }))
    }

    const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        const files = Array.from(e.target.files || [])
        const validFiles = files.filter(file => {
            const validTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/webp', 'video/mp4', 'video/avi', 'video/mov']
            return validTypes.includes(file.type)
        })

        if (validFiles.length !== files.length) {
            setError('Some files were skipped. Only images and videos are allowed.')
        }

        setFormData(prev => ({
            ...prev,
            multimedia: [...prev.multimedia, ...validFiles]
        }))
    }

    const removeFile = (index: number) => {
        setFormData(prev => ({
            ...prev,
            multimedia: prev.multimedia.filter((_, i) => i !== index)
        }))
    }

    const handleLocationSearch = async () => {
        if (!formData.location.trim()) return

        try {
            // Use a geocoding service to get coordinates
            const response = await fetch(`https://api.mapbox.com/geocoding/v5/mapbox.places/${encodeURIComponent(formData.location)}.json?access_token=${process.env.NEXT_PUBLIC_MAPBOX_TOKEN}`)
            const data = await response.json()

            if (data.features && data.features.length > 0) {
                const [lng, lat] = data.features[0].center
                setFormData(prev => ({
                    ...prev,
                    latitude: lat,
                    longitude: lng
                }))
            }
        } catch (err) {
            console.error('Failed to geocode location:', err)
        }
    }

    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault()
        setLoading(true)
        setError(null)

        try {
            const token = localStorage.getItem('authToken')
            if (!token) {
                throw new Error('Please log in to create a tour')
            }

            // First upload multimedia files if any
            let multimediaUrls: string[] = []
            if (formData.multimedia.length > 0) {
                const formDataUpload = new FormData()
                formData.multimedia.forEach(file => {
                    formDataUpload.append('files', file)
                })

                const uploadResponse = await fetch('/api/upload/multimedia', {
                    method: 'POST',
                    headers: {
                        'Authorization': `Bearer ${token}`
                    },
                    body: formDataUpload
                })

                if (!uploadResponse.ok) {
                    throw new Error('Failed to upload multimedia files')
                }

                const uploadData = await uploadResponse.json()
                multimediaUrls = uploadData.urls
            }

            // Create the tour
            const tourData = {
                ...formData,
                multimedia: multimediaUrls
            }

            const response = await fetch('/api/tours', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${token}`
                },
                body: JSON.stringify(tourData)
            })

            if (!response.ok) {
                const errorData = await response.json()
                throw new Error(errorData.message || 'Failed to create tour')
            }

            router.push('/dashboard')
        } catch (err) {
            setError(err instanceof Error ? err.message : 'An error occurred')
        } finally {
            setLoading(false)
        }
    }

    return (
        <div className="min-h-screen bg-gray-50">
            <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
                {/* Header */}
                <div className="flex items-center mb-8">
                    <Link
                        href="/dashboard"
                        className="mr-4 p-2 rounded-lg hover:bg-gray-200"
                    >
                        <ArrowLeft className="h-6 w-6" />
                    </Link>
                    <div>
                        <h1 className="text-3xl font-bold text-gray-900">Create New Tour</h1>
                        <p className="text-gray-600 mt-2">Fill in the details to create your tour</p>
                    </div>
                </div>

                {/* Form */}
                <form onSubmit={handleSubmit} className="space-y-8">
                    <div className="bg-white shadow rounded-lg p-6">
                        <h2 className="text-xl font-semibold text-gray-900 mb-6">Tour Information</h2>

                        <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                            {/* Title */}
                            <div className="md:col-span-2">
                                <label htmlFor="title" className="block text-sm font-medium text-gray-700 mb-2">
                                    Tour Title *
                                </label>
                                <input
                                    type="text"
                                    id="title"
                                    name="title"
                                    required
                                    value={formData.title}
                                    onChange={handleInputChange}
                                    className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                                    placeholder="Enter an attractive title for your tour"
                                />
                            </div>

                            {/* Description */}
                            <div className="md:col-span-2">
                                <label htmlFor="description" className="block text-sm font-medium text-gray-700 mb-2">
                                    Description *
                                </label>
                                <textarea
                                    id="description"
                                    name="description"
                                    required
                                    rows={4}
                                    value={formData.description}
                                    onChange={handleInputChange}
                                    className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                                    placeholder="Describe what makes this tour special..."
                                />
                            </div>

                            {/* Location */}
                            <div className="md:col-span-2">
                                <label htmlFor="location" className="block text-sm font-medium text-gray-700 mb-2">
                                    Location *
                                </label>
                                <div className="flex gap-2">
                                    <input
                                        type="text"
                                        id="location"
                                        name="location"
                                        required
                                        value={formData.location}
                                        onChange={handleInputChange}
                                        className="flex-1 px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                                        placeholder="Enter city, address, or landmark"
                                    />
                                    <button
                                        type="button"
                                        onClick={handleLocationSearch}
                                        className="px-4 py-2 bg-gray-100 text-gray-700 rounded-md hover:bg-gray-200 flex items-center gap-2"
                                    >
                                        <MapPin className="h-4 w-4" />
                                        Search
                                    </button>
                                </div>
                                {(formData.latitude !== 0 || formData.longitude !== 0) && (
                                    <p className="text-sm text-gray-600 mt-1">
                                        Coordinates: {formData.latitude.toFixed(6)}, {formData.longitude.toFixed(6)}
                                    </p>
                                )}
                            </div>

                            {/* Price */}
                            <div>
                                <label htmlFor="price" className="block text-sm font-medium text-gray-700 mb-2">
                                    Price per Person ($) *
                                </label>
                                <div className="relative">
                                    <DollarSign className="absolute left-3 top-3 h-4 w-4 text-gray-400" />
                                    <input
                                        type="number"
                                        id="price"
                                        name="price"
                                        required
                                        min="0"
                                        step="0.01"
                                        value={formData.price || ''}
                                        onChange={handleInputChange}
                                        className="w-full pl-10 pr-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                                        placeholder="0.00"
                                    />
                                </div>
                            </div>

                            {/* Duration */}
                            <div>
                                <label htmlFor="duration" className="block text-sm font-medium text-gray-700 mb-2">
                                    Duration (hours) *
                                </label>
                                <div className="relative">
                                    <Clock className="absolute left-3 top-3 h-4 w-4 text-gray-400" />
                                    <input
                                        type="number"
                                        id="duration"
                                        name="duration"
                                        required
                                        min="1"
                                        max="24"
                                        value={formData.duration}
                                        onChange={handleInputChange}
                                        className="w-full pl-10 pr-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                                    />
                                </div>
                            </div>

                            {/* Max Participants */}
                            <div>
                                <label htmlFor="maxParticipants" className="block text-sm font-medium text-gray-700 mb-2">
                                    Max Participants *
                                </label>
                                <div className="relative">
                                    <Users className="absolute left-3 top-3 h-4 w-4 text-gray-400" />
                                    <input
                                        type="number"
                                        id="maxParticipants"
                                        name="maxParticipants"
                                        required
                                        min="1"
                                        max="50"
                                        value={formData.maxParticipants}
                                        onChange={handleInputChange}
                                        className="w-full pl-10 pr-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                                    />
                                </div>
                            </div>
                        </div>
                    </div>

                    {/* Multimedia Upload */}
                    <div className="bg-white shadow rounded-lg p-6">
                        <h2 className="text-xl font-semibold text-gray-900 mb-6">Photos & Videos</h2>

                        <div className="space-y-4">
                            <div>
                                <label htmlFor="multimedia" className="block text-sm font-medium text-gray-700 mb-2">
                                    Upload Images & Videos
                                </label>
                                <div className="mt-1 flex justify-center px-6 pt-5 pb-6 border-2 border-gray-300 border-dashed rounded-md">
                                    <div className="space-y-1 text-center">
                                        <Upload className="mx-auto h-12 w-12 text-gray-400" />
                                        <div className="flex text-sm text-gray-600">
                                            <label
                                                htmlFor="multimedia"
                                                className="relative cursor-pointer bg-white rounded-md font-medium text-blue-600 hover:text-blue-500 focus-within:outline-none focus-within:ring-2 focus-within:ring-offset-2 focus-within:ring-blue-500"
                                            >
                                                <span>Upload files</span>
                                                <input
                                                    id="multimedia"
                                                    name="multimedia"
                                                    type="file"
                                                    multiple
                                                    accept="image/*,video/*"
                                                    onChange={handleFileChange}
                                                    className="sr-only"
                                                />
                                            </label>
                                            <p className="pl-1">or drag and drop</p>
                                        </div>
                                        <p className="text-xs text-gray-500">
                                            PNG, JPG, GIF, WEBP, MP4, AVI, MOV up to 10MB each
                                        </p>
                                    </div>
                                </div>
                            </div>

                            {/* File Preview */}
                            {formData.multimedia.length > 0 && (
                                <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
                                    {formData.multimedia.map((file, index) => (
                                        <div key={index} className="relative">
                                            {file.type.startsWith('image/') ? (
                                                <img
                                                    src={URL.createObjectURL(file)}
                                                    alt={file.name}
                                                    className="w-full h-24 object-cover rounded-lg"
                                                />
                                            ) : (
                                                <div className="w-full h-24 bg-gray-200 rounded-lg flex items-center justify-center">
                                                    <Upload className="h-8 w-8 text-gray-400" />
                                                </div>
                                            )}
                                            <button
                                                type="button"
                                                onClick={() => removeFile(index)}
                                                className="absolute -top-2 -right-2 bg-red-500 text-white rounded-full p-1 hover:bg-red-600"
                                                title="Remove file"
                                            >
                                                <X className="h-4 w-4" />
                                            </button>
                                            <p className="text-xs text-gray-600 mt-1 truncate">{file.name}</p>
                                        </div>
                                    ))}
                                </div>
                            )}
                        </div>
                    </div>

                    {/* Error Display */}
                    {error && (
                        <div className="bg-red-50 border border-red-200 rounded-md p-4">
                            <p className="text-red-800">{error}</p>
                        </div>
                    )}

                    {/* Submit Button */}
                    <div className="flex justify-end">
                        <button
                            type="submit"
                            disabled={loading}
                            className="bg-blue-600 text-white px-8 py-3 rounded-lg hover:bg-blue-700 disabled:opacity-50 disabled:cursor-not-allowed flex items-center gap-2"
                        >
                            {loading ? (
                                <>
                                    <div className="animate-spin rounded-full h-4 w-4 border-b-2 border-white"></div>
                                    Creating Tour...
                                </>
                            ) : (
                                'Create Tour'
                            )}
                        </button>
                    </div>
                </form>
            </div>
        </div>
    )
}
