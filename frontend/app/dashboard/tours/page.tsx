'use client'

import { useState, useEffect } from 'react'
import Link from 'next/link'
import { Edit, Trash2, Eye, Plus, Search } from 'lucide-react'

interface Tour {
    id: string
    title: string
    description: string
    location: string
    price: number
    duration: number
    maxParticipants: number
    multimedia: string[]
    isActive: boolean
    createdAt: string
    updatedAt: string
}

export default function ManageTours() {
    const [tours, setTours] = useState<Tour[]>([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState<string | null>(null)
    const [searchTerm, setSearchTerm] = useState('')
    const [statusFilter, setStatusFilter] = useState<'all' | 'active' | 'inactive'>('all')

    useEffect(() => {
        fetchGuideTours()
    }, [])

    const fetchGuideTours = async () => {
        try {
            setLoading(true)
            const token = localStorage.getItem('authToken')
            if (!token) {
                setError('Please log in to access your tours')
                return
            }

            const response = await fetch('/api/tours?guideId=current', {
                headers: {
                    'Authorization': `Bearer ${token}`
                }
            })

            if (!response.ok) {
                throw new Error('Failed to fetch tours')
            }

            const data = await response.json()
            setTours(data)
        } catch (err) {
            setError(err instanceof Error ? err.message : 'An error occurred')
        } finally {
            setLoading(false)
        }
    }

    const toggleTourStatus = async (tourId: string, currentStatus: boolean) => {
        try {
            const token = localStorage.getItem('authToken')
            const response = await fetch(`/api/tours/${tourId}`, {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${token}`
                },
                body: JSON.stringify({ isActive: !currentStatus })
            })

            if (!response.ok) {
                throw new Error('Failed to update tour status')
            }

            // Refresh tours list
            fetchGuideTours()
        } catch (err) {
            setError(err instanceof Error ? err.message : 'Failed to update tour')
        }
    }

    const deleteTour = async (tourId: string) => {
        if (!confirm('Are you sure you want to delete this tour? This action cannot be undone.')) {
            return
        }

        try {
            const token = localStorage.getItem('authToken')
            const response = await fetch(`/api/tours/${tourId}`, {
                method: 'DELETE',
                headers: {
                    'Authorization': `Bearer ${token}`
                }
            })

            if (!response.ok) {
                throw new Error('Failed to delete tour')
            }

            // Refresh tours list
            fetchGuideTours()
        } catch (err) {
            setError(err instanceof Error ? err.message : 'Failed to delete tour')
        }
    }

    const filteredTours = tours.filter(tour => {
        const matchesSearch = tour.title.toLowerCase().includes(searchTerm.toLowerCase()) ||
            tour.location.toLowerCase().includes(searchTerm.toLowerCase())
        const matchesStatus = statusFilter === 'all' ||
            (statusFilter === 'active' && tour.isActive) ||
            (statusFilter === 'inactive' && !tour.isActive)
        return matchesSearch && matchesStatus
    })

    if (loading) {
        return (
            <div className="min-h-screen bg-gray-50 flex items-center justify-center">
                <div className="text-center">
                    <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto"></div>
                    <p className="mt-4 text-gray-600">Loading your tours...</p>
                </div>
            </div>
        )
    }

    if (error) {
        return (
            <div className="min-h-screen bg-gray-50 flex items-center justify-center">
                <div className="text-center">
                    <div className="text-red-600 text-lg font-semibold mb-4">Error</div>
                    <p className="text-gray-600 mb-4">{error}</p>
                    <button
                        onClick={fetchGuideTours}
                        className="bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700"
                    >
                        Try Again
                    </button>
                </div>
            </div>
        )
    }

    return (
        <div className="min-h-screen bg-gray-50">
            <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
                {/* Header */}
                <div className="flex justify-between items-center mb-8">
                    <div>
                        <h1 className="text-3xl font-bold text-gray-900">Manage Tours</h1>
                        <p className="text-gray-600 mt-2">Edit, delete, and monitor your tours</p>
                    </div>
                    <Link
                        href="/dashboard/tours/create"
                        className="bg-blue-600 text-white px-6 py-3 rounded-lg hover:bg-blue-700 flex items-center gap-2"
                    >
                        <Plus className="h-5 w-5" />
                        Create New Tour
                    </Link>
                </div>

                {/* Filters */}
                <div className="bg-white shadow rounded-lg p-6 mb-6">
                    <div className="flex flex-col md:flex-row gap-4">
                        <div className="flex-1">
                            <div className="relative">
                                <Search className="absolute left-3 top-3 h-4 w-4 text-gray-400" />
                                <input
                                    type="text"
                                    placeholder="Search tours by title or location..."
                                    value={searchTerm}
                                    onChange={(e) => setSearchTerm(e.target.value)}
                                    className="w-full pl-10 pr-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                                />
                            </div>
                        </div>
                        <div>
                            <label htmlFor="status-filter" className="sr-only">Filter by status</label>
                            <select
                                id="status-filter"
                                value={statusFilter}
                                onChange={(e) => setStatusFilter(e.target.value as 'all' | 'active' | 'inactive')}
                                className="px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                            >
                                <option value="all">All Tours</option>
                                <option value="active">Active Only</option>
                                <option value="inactive">Inactive Only</option>
                            </select>
                        </div>
                    </div>
                </div>

                {/* Tours Grid */}
                {filteredTours.length === 0 ? (
                    <div className="bg-white shadow rounded-lg p-12 text-center">
                        <div className="text-gray-400 mb-4">
                            <Search className="mx-auto h-12 w-12" />
                        </div>
                        <h3 className="text-lg font-medium text-gray-900 mb-2">No tours found</h3>
                        <p className="text-gray-600 mb-6">
                            {tours.length === 0
                                ? "You haven't created any tours yet."
                                : "Try adjusting your search or filters."}
                        </p>
                        {tours.length === 0 && (
                            <Link
                                href="/dashboard/tours/create"
                                className="inline-flex items-center px-4 py-2 border border-transparent shadow-sm text-sm font-medium rounded-md text-white bg-blue-600 hover:bg-blue-700"
                            >
                                <Plus className="h-5 w-5 mr-2" />
                                Create Your First Tour
                            </Link>
                        )}
                    </div>
                ) : (
                    <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                        {filteredTours.map((tour) => (
                            <div key={tour.id} className="bg-white shadow rounded-lg overflow-hidden">
                                {/* Tour Image */}
                                <div className="h-48 bg-gray-200 relative">
                                    {tour.multimedia.length > 0 ? (
                                        <img
                                            src={tour.multimedia[0]}
                                            alt={tour.title}
                                            className="w-full h-full object-cover"
                                        />
                                    ) : (
                                        <div className="w-full h-full flex items-center justify-center">
                                            <div className="text-gray-400 text-4xl">📷</div>
                                        </div>
                                    )}

                                    {/* Status Badge */}
                                    <div className={`absolute top-4 right-4 px-2 py-1 rounded-full text-xs font-medium ${tour.isActive
                                            ? 'bg-green-100 text-green-800'
                                            : 'bg-red-100 text-red-800'
                                        }`}>
                                        {tour.isActive ? 'Active' : 'Inactive'}
                                    </div>
                                </div>

                                {/* Tour Info */}
                                <div className="p-6">
                                    <h3 className="text-lg font-semibold text-gray-900 mb-2">{tour.title}</h3>
                                    <p className="text-gray-600 text-sm mb-3 line-clamp-2">{tour.description}</p>

                                    <div className="space-y-2 mb-4">
                                        <div className="flex items-center text-sm text-gray-600">
                                            <div className="w-4 h-4 mr-2">📍</div>
                                            {tour.location}
                                        </div>
                                        <div className="flex items-center text-sm text-gray-600">
                                            <div className="w-4 h-4 mr-2">⏰</div>
                                            {tour.duration} hours
                                        </div>
                                        <div className="flex items-center text-sm text-gray-600">
                                            <div className="w-4 h-4 mr-2">👥</div>
                                            Max {tour.maxParticipants} people
                                        </div>
                                    </div>

                                    <div className="flex items-center justify-between mb-4">
                                        <span className="text-2xl font-bold text-gray-900">${tour.price}</span>
                                        <span className="text-sm text-gray-500">per person</span>
                                    </div>

                                    {/* Actions */}
                                    <div className="flex justify-between items-center">
                                        <div className="flex space-x-2">
                                            <Link
                                                href={`/tours/${tour.id}`}
                                                className="p-2 text-blue-600 hover:bg-blue-50 rounded-lg"
                                                title="View tour"
                                            >
                                                <Eye className="h-5 w-5" />
                                            </Link>
                                            <Link
                                                href={`/dashboard/tours/${tour.id}/edit`}
                                                className="p-2 text-indigo-600 hover:bg-indigo-50 rounded-lg"
                                                title="Edit tour"
                                            >
                                                <Edit className="h-5 w-5" />
                                            </Link>
                                            <button
                                                onClick={() => deleteTour(tour.id)}
                                                className="p-2 text-red-600 hover:bg-red-50 rounded-lg"
                                                title="Delete tour"
                                            >
                                                <Trash2 className="h-5 w-5" />
                                            </button>
                                        </div>

                                        <button
                                            onClick={() => toggleTourStatus(tour.id, tour.isActive)}
                                            className={`px-3 py-1 rounded-full text-xs font-medium ${tour.isActive
                                                    ? 'bg-red-100 text-red-800 hover:bg-red-200'
                                                    : 'bg-green-100 text-green-800 hover:bg-green-200'
                                                }`}
                                        >
                                            {tour.isActive ? 'Deactivate' : 'Activate'}
                                        </button>
                                    </div>
                                </div>
                            </div>
                        ))}
                    </div>
                )}

                {/* Summary */}
                <div className="mt-8 bg-white shadow rounded-lg p-6">
                    <h2 className="text-lg font-semibold text-gray-900 mb-4">Summary</h2>
                    <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
                        <div className="text-center">
                            <div className="text-2xl font-bold text-gray-900">{tours.length}</div>
                            <div className="text-sm text-gray-600">Total Tours</div>
                        </div>
                        <div className="text-center">
                            <div className="text-2xl font-bold text-green-600">
                                {tours.filter(t => t.isActive).length}
                            </div>
                            <div className="text-sm text-gray-600">Active Tours</div>
                        </div>
                        <div className="text-center">
                            <div className="text-2xl font-bold text-blue-600">
                                {filteredTours.length}
                            </div>
                            <div className="text-sm text-gray-600">Filtered Results</div>
                        </div>
                        <div className="text-center">
                            <div className="text-2xl font-bold text-purple-600">
                                ${tours.length > 0 ? Math.round(tours.reduce((sum, t) => sum + t.price, 0) / tours.length) : 0}
                            </div>
                            <div className="text-sm text-gray-600">Avg Price</div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    )
}
