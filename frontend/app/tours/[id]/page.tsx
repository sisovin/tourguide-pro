'use client'

import { useState, useEffect } from 'react'
import { useParams, useRouter } from 'next/navigation'
import { MapPin, Calendar, Users, Star, ArrowLeft, CreditCard } from 'lucide-react'

interface Tour {
    id: string
    title: string
    description: string
    location: string
    price: number
    duration: number
    maxParticipants: number
    rating: number
    imageUrl?: string
    isActive: boolean
}

export default function TourDetailPage() {
    const params = useParams()
    const router = useRouter()
    const [tour, setTour] = useState<Tour | null>(null)
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState<string | null>(null)

    useEffect(() => {
        if (params.id) {
            fetchTour(params.id as string)
        }
    }, [params.id])

    const fetchTour = async (id: string) => {
        try {
            const response = await fetch(`${process.env.NEXT_PUBLIC_API_URL}/tours/${id}`)
            if (response.ok) {
                const data = await response.json()
                setTour(data)
            } else if (response.status === 404) {
                setError('Tour not found')
            } else {
                setError('Failed to load tour')
            }
        } catch (error) {
            console.error('Failed to fetch tour:', error)
            setError('Failed to load tour')
        } finally {
            setLoading(false)
        }
    }

    if (loading) {
        return (
            <div className="min-h-screen flex items-center justify-center">
                <div className="text-lg">Loading tour details...</div>
            </div>
        )
    }

    if (error || !tour) {
        return (
            <div className="min-h-screen flex items-center justify-center">
                <div className="text-center">
                    <h1 className="text-2xl font-bold text-gray-900 mb-4">Error</h1>
                    <p className="text-gray-600 mb-4">{error || 'Tour not found'}</p>
                    <button
                        onClick={() => router.push('/tours')}
                        className="bg-blue-600 text-white px-4 py-2 rounded-md hover:bg-blue-700"
                    >
                        Back to Tours
                    </button>
                </div>
            </div>
        )
    }

    return (
        <div className="min-h-screen bg-gray-50">
            {/* Header */}
            <div className="bg-white shadow-sm">
                <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-4">
                    <button
                        onClick={() => router.push('/tours')}
                        className="flex items-center text-gray-600 hover:text-gray-900 mb-4"
                    >
                        <ArrowLeft className="h-5 w-5 mr-2" />
                        Back to Tours
                    </button>
                </div>
            </div>

            <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
                <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
                    {/* Tour Image */}
                    <div className="bg-white rounded-lg shadow-sm overflow-hidden">
                        <div className="h-96 bg-gradient-to-br from-blue-400 to-blue-600 flex items-center justify-center">
                            <MapPin className="h-24 w-24 text-white" />
                        </div>
                    </div>

                    {/* Tour Details */}
                    <div className="space-y-6">
                        <div>
                            <h1 className="text-3xl font-bold text-gray-900 mb-2">{tour.title}</h1>
                            <div className="flex items-center text-gray-600 mb-4">
                                <MapPin className="h-5 w-5 mr-2" />
                                {tour.location}
                            </div>
                            <div className="flex items-center mb-4">
                                <Star className="h-5 w-5 text-yellow-400 fill-current" />
                                <span className="text-lg font-semibold ml-1">{tour.rating.toFixed(1)}</span>
                            </div>
                        </div>

                        <div className="bg-white rounded-lg shadow-sm p-6">
                            <h2 className="text-xl font-semibold mb-4">Tour Details</h2>
                            <div className="grid grid-cols-2 gap-4">
                                <div className="flex items-center">
                                    <Calendar className="h-5 w-5 text-gray-400 mr-2" />
                                    <div>
                                        <div className="font-medium">Duration</div>
                                        <div className="text-sm text-gray-600">{tour.duration} hours</div>
                                    </div>
                                </div>
                                <div className="flex items-center">
                                    <Users className="h-5 w-5 text-gray-400 mr-2" />
                                    <div>
                                        <div className="font-medium">Max Participants</div>
                                        <div className="text-sm text-gray-600">{tour.maxParticipants} people</div>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <div className="bg-white rounded-lg shadow-sm p-6">
                            <h2 className="text-xl font-semibold mb-4">Description</h2>
                            <p className="text-gray-700 leading-relaxed">{tour.description}</p>
                        </div>

                        <div className="bg-white rounded-lg shadow-sm p-6">
                            <div className="flex items-center justify-between mb-4">
                                <div>
                                    <div className="text-3xl font-bold text-gray-900">${tour.price}</div>
                                    <div className="text-sm text-gray-600">per person</div>
                                </div>
                                <button
                                    onClick={() => router.push(`/booking?tourId=${tour.id}`)}
                                    className="bg-blue-600 text-white px-8 py-3 rounded-md hover:bg-blue-700 transition-colors flex items-center"
                                >
                                    <CreditCard className="h-5 w-5 mr-2" />
                                    Book Now
                                </button>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    )
}
