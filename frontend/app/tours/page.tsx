'use client'

import { useState, useEffect } from 'react'
import { Search, MapPin, Calendar, Users, Star } from 'lucide-react'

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

export default function ToursPage() {
    const [tours, setTours] = useState<Tour[]>([])
    const [loading, setLoading] = useState(true)
    const [search, setSearch] = useState('')
    const [location, setLocation] = useState('')
    const [filteredTours, setFilteredTours] = useState<Tour[]>([])

    useEffect(() => {
        fetchTours()
    }, [])

    useEffect(() => {
        let filtered = tours

        if (search) {
            filtered = filtered.filter(tour =>
                tour.title.toLowerCase().includes(search.toLowerCase()) ||
                tour.description.toLowerCase().includes(search.toLowerCase())
            )
        }

        if (location) {
            filtered = filtered.filter(tour =>
                tour.location.toLowerCase().includes(location.toLowerCase())
            )
        }

        setFilteredTours(filtered)
    }, [tours, search, location])

    const fetchTours = async () => {
        try {
            const response = await fetch(`${process.env.NEXT_PUBLIC_API_URL}/tours`)
            if (response.ok) {
                const data = await response.json()
                setTours(data)
            }
        } catch (error) {
            console.error('Failed to fetch tours:', error)
        } finally {
            setLoading(false)
        }
    }

    if (loading) {
        return (
            <div className="min-h-screen flex items-center justify-center">
                <div className="text-lg">Loading tours...</div>
            </div>
        )
    }

    return (
        <div className="min-h-screen bg-gray-50">
            {/* Header */}
            <div className="bg-white shadow-sm">
                <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6">
                    <h1 className="text-3xl font-bold text-gray-900">Discover Tours</h1>
                    <p className="mt-2 text-gray-600">Find and book amazing tours around the world</p>
                </div>
            </div>

            {/* Search and Filters */}
            <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6">
                <div className="bg-white rounded-lg shadow-sm p-6 mb-8">
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                        <div className="relative">
                            <Search className="absolute left-3 top-3 h-5 w-5 text-gray-400" />
                            <input
                                type="text"
                                placeholder="Search tours..."
                                value={search}
                                onChange={(e) => setSearch(e.target.value)}
                                className="w-full pl-10 pr-4 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                            />
                        </div>
                        <div className="relative">
                            <MapPin className="absolute left-3 top-3 h-5 w-5 text-gray-400" />
                            <input
                                type="text"
                                placeholder="Location..."
                                value={location}
                                onChange={(e) => setLocation(e.target.value)}
                                className="w-full pl-10 pr-4 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                            />
                        </div>
                    </div>
                </div>

                {/* Tours Grid */}
                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                    {filteredTours.map((tour) => (
                        <TourCard key={tour.id} tour={tour} />
                    ))}
                </div>

                {filteredTours.length === 0 && (
                    <div className="text-center py-12">
                        <p className="text-gray-500 text-lg">No tours found matching your criteria.</p>
                    </div>
                )}
            </div>
        </div>
    )
}

function TourCard({ tour }: { tour: Tour }) {
    return (
        <div className="bg-white rounded-lg shadow-sm overflow-hidden hover:shadow-md transition-shadow">
            {/* Tour Image Placeholder */}
            <div className="h-48 bg-gradient-to-br from-blue-400 to-blue-600 flex items-center justify-center">
                <MapPin className="h-12 w-12 text-white" />
            </div>

            <div className="p-6">
                <h3 className="text-xl font-semibold text-gray-900 mb-2">{tour.title}</h3>
                <p className="text-gray-600 text-sm mb-4 line-clamp-2">{tour.description}</p>

                <div className="flex items-center text-sm text-gray-500 mb-4">
                    <MapPin className="h-4 w-4 mr-1" />
                    {tour.location}
                </div>

                <div className="flex items-center justify-between mb-4">
                    <div className="flex items-center text-sm text-gray-500">
                        <Calendar className="h-4 w-4 mr-1" />
                        {tour.duration} hours
                    </div>
                    <div className="flex items-center text-sm text-gray-500">
                        <Users className="h-4 w-4 mr-1" />
                        Max {tour.maxParticipants}
                    </div>
                </div>

                <div className="flex items-center justify-between">
                    <div className="flex items-center">
                        <Star className="h-4 w-4 text-yellow-400 fill-current" />
                        <span className="text-sm text-gray-600 ml-1">{tour.rating.toFixed(1)}</span>
                    </div>
                    <div className="text-right">
                        <div className="text-2xl font-bold text-gray-900">${tour.price}</div>
                        <div className="text-sm text-gray-500">per person</div>
                    </div>
                </div>

                <a
                    href={`/tours/${tour.id}`}
                    className="mt-4 w-full bg-blue-600 text-white py-2 px-4 rounded-md hover:bg-blue-700 transition-colors text-center block"
                >
                    View Details
                </a>
            </div>
        </div>
    )
}
