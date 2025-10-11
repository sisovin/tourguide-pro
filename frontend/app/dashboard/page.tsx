'use client'

import { useState, useEffect } from 'react'
import Link from 'next/link'
import { Plus, Edit, Trash2, Eye, MapPin, Clock, Users, DollarSign } from 'lucide-react'

interface Tour {
    id: string
    title: string
    description: string
    location: string
    latitude: number
    longitude: number
    price: number
    duration: number
    multimedia: string[]
    isActive: boolean
    createdAt: string
    updatedAt: string
    maxParticipants: number
}

export default function GuideDashboard() {
    const [tours, setTours] = useState<Tour[]>([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState<string | null>(null)

    useEffect(() => {
        fetchGuideTours()
    }, [])

    const fetchGuideTours = async () => {
        try {
            setLoading(true)
            const token = localStorage.getItem('authToken')
            if (!token) {
                setError('Please log in to access your dashboard')
                return
            }

            const response = await fetch(`${process.env.NEXT_PUBLIC_API_URL}/tours/guide`, {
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
            const response = await fetch(`${process.env.NEXT_PUBLIC_API_URL}/tours/${tourId}`, {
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
            const response = await fetch(`${process.env.NEXT_PUBLIC_API_URL}/tours/${tourId}`, {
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
                        <h1 className="text-3xl font-bold text-gray-900">Guide Dashboard</h1>
                        <p className="text-gray-600 mt-2">Manage your tours and track bookings</p>
                    </div>
                    <Link
                        href="/dashboard/tours/create"
                        className="bg-blue-600 text-white px-6 py-3 rounded-lg hover:bg-blue-700 flex items-center gap-2"
                    >
                        <Plus className="h-5 w-5" />
                        Create New Tour
                    </Link>
                </div>

                {/* Stats Cards */}
                <div className="grid grid-cols-1 md:grid-cols-4 gap-6 mb-8">
                    <div className="bg-white p-6 rounded-lg shadow">
                        <div className="flex items-center">
                            <div className="p-2 bg-blue-100 rounded-lg">
                                <MapPin className="h-6 w-6 text-blue-600" />
                            </div>
                            <div className="ml-4">
                                <p className="text-sm font-medium text-gray-600">Total Tours</p>
                                <p className="text-2xl font-bold text-gray-900">{tours.length}</p>
                            </div>
                        </div>
                    </div>

                    <div className="bg-white p-6 rounded-lg shadow">
                        <div className="flex items-center">
                            <div className="p-2 bg-green-100 rounded-lg">
                                <Eye className="h-6 w-6 text-green-600" />
                            </div>
                            <div className="ml-4">
                                <p className="text-sm font-medium text-gray-600">Active Tours</p>
                                <p className="text-2xl font-bold text-gray-900">
                                    {tours.filter(t => t.isActive).length}
                                </p>
                            </div>
                        </div>
                    </div>

                    <div className="bg-white p-6 rounded-lg shadow">
                        <div className="flex items-center">
                            <div className="p-2 bg-yellow-100 rounded-lg">
                                <Clock className="h-6 w-6 text-yellow-600" />
                            </div>
                            <div className="ml-4">
                                <p className="text-sm font-medium text-gray-600">Avg Duration</p>
                                <p className="text-2xl font-bold text-gray-900">
                                    {tours.length > 0
                                        ? Math.round(tours.reduce((sum, t) => sum + t.duration, 0) / tours.length)
                                        : 0}h
                                </p>
                            </div>
                        </div>
                    </div>

                    <div className="bg-white p-6 rounded-lg shadow">
                        <div className="flex items-center">
                            <div className="p-2 bg-purple-100 rounded-lg">
                                <DollarSign className="h-6 w-6 text-purple-600" />
                            </div>
                            <div className="ml-4">
                                <p className="text-sm font-medium text-gray-600">Avg Price</p>
                                <p className="text-2xl font-bold text-gray-900">
                                    ${tours.length > 0
                                        ? Math.round(tours.reduce((sum, t) => sum + t.price, 0) / tours.length)
                                        : 0}
                                </p>
                            </div>
                        </div>
                    </div>
                </div>

                {/* Tours List */}
                <div className="bg-white shadow rounded-lg">
                    <div className="px-6 py-4 border-b border-gray-200">
                        <h2 className="text-lg font-medium text-gray-900">Your Tours</h2>
                    </div>

                    {tours.length === 0 ? (
                        <div className="px-6 py-12 text-center">
                            <MapPin className="mx-auto h-12 w-12 text-gray-400" />
                            <h3 className="mt-2 text-sm font-medium text-gray-900">No tours yet</h3>
                            <p className="mt-1 text-sm text-gray-500">
                                Get started by creating your first tour.
                            </p>
                            <div className="mt-6">
                                <Link
                                    href="/dashboard/tours/create"
                                    className="inline-flex items-center px-4 py-2 border border-transparent shadow-sm text-sm font-medium rounded-md text-white bg-blue-600 hover:bg-blue-700"
                                >
                                    <Plus className="h-5 w-5 mr-2" />
                                    Create Tour
                                </Link>
                            </div>
                        </div>
                    ) : (
                        <div className="overflow-x-auto">
                            <table className="min-w-full divide-y divide-gray-200">
                                <thead className="bg-gray-50">
                                    <tr>
                                        <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                            Tour
                                        </th>
                                        <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                            Location
                                        </th>
                                        <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                            Price
                                        </th>
                                        <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                            Status
                                        </th>
                                        <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                            Actions
                                        </th>
                                    </tr>
                                </thead>
                                <tbody className="bg-white divide-y divide-gray-200">
                                    {tours.map((tour) => (
                                        <tr key={tour.id}>
                                            <td className="px-6 py-4 whitespace-nowrap">
                                                <div className="flex items-center">
                                                    <div className="flex-shrink-0 h-10 w-10">
                                                        {tour.multimedia.length > 0 ? (
                                                            <img
                                                                className="h-10 w-10 rounded-lg object-cover"
                                                                src={tour.multimedia[0]}
                                                                alt={tour.title}
                                                            />
                                                        ) : (
                                                            <div className="h-10 w-10 rounded-lg bg-gray-200 flex items-center justify-center">
                                                                <MapPin className="h-6 w-6 text-gray-400" />
                                                            </div>
                                                        )}
                                                    </div>
                                                    <div className="ml-4">
                                                        <div className="text-sm font-medium text-gray-900">
                                                            {tour.title}
                                                        </div>
                                                        <div className="text-sm text-gray-500">
                                                            {tour.duration}h • Max {tour.maxParticipants} people
                                                        </div>
                                                    </div>
                                                </div>
                                            </td>
                                            <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                                                {tour.location}
                                            </td>
                                            <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                                                ${tour.price}
                                            </td>
                                            <td className="px-6 py-4 whitespace-nowrap">
                                                <button
                                                    onClick={() => toggleTourStatus(tour.id, tour.isActive)}
                                                    className={`inline-flex px-2 py-1 text-xs font-semibold rounded-full ${tour.isActive
                                                        ? 'bg-green-100 text-green-800'
                                                        : 'bg-red-100 text-red-800'
                                                        }`}
                                                >
                                                    {tour.isActive ? 'Active' : 'Inactive'}
                                                </button>
                                            </td>
                                            <td className="px-6 py-4 whitespace-nowrap text-sm font-medium">
                                                <div className="flex space-x-2">
                                                    <Link
                                                        href={`/tours/${tour.id}`}
                                                        className="text-blue-600 hover:text-blue-900"
                                                        title="View tour"
                                                    >
                                                        <Eye className="h-5 w-5" />
                                                    </Link>
                                                    <Link
                                                        href={`/dashboard/tours/${tour.id}/edit`}
                                                        className="text-indigo-600 hover:text-indigo-900"
                                                        title="Edit tour"
                                                    >
                                                        <Edit className="h-5 w-5" />
                                                    </Link>
                                                    <button
                                                        onClick={() => deleteTour(tour.id)}
                                                        className="text-red-600 hover:text-red-900"
                                                        title="Delete tour"
                                                    >
                                                        <Trash2 className="h-5 w-5" />
                                                    </button>
                                                </div>
                                            </td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>
                    )}
                </div>
            </div>
        </div>
    )
}
