'use client'

import { useState, useEffect } from 'react'
import { useRouter, useSearchParams } from 'next/navigation'
import { Calendar, Users, CreditCard, CheckCircle, ArrowLeft } from 'lucide-react'
import { StripeCheckout, createBooking } from '@/lib/stripe/stripe'

interface Tour {
    id: string
    title: string
    description: string
    location: string
    price: number
    duration: number
    maxParticipants: number
    rating: number
}

interface BookingRequest {
    tourId: string
    date: string
    participants: number
    notes?: string
}

export function BookingPageContent() {
    const router = useRouter()
    const searchParams = useSearchParams()
    const [tour, setTour] = useState<Tour | null>(null)
    const [loading, setLoading] = useState(true)
    const [booking, setBooking] = useState<BookingRequest>({
        tourId: '',
        date: '',
        participants: 1,
        notes: ''
    })
    const [step, setStep] = useState<'details' | 'payment' | 'confirmation'>('details')
    const [bookingId, setBookingId] = useState<string>('')

    useEffect(() => {
        const tourId = searchParams.get('tourId')
        const date = searchParams.get('date')
        const participants = searchParams.get('participants')

        if (tourId) {
            // Fetch tour details
            fetchTourDetails(tourId)

            setBooking(prev => ({
                ...prev,
                tourId,
                date: date || '',
                participants: participants ? parseInt(participants) : 1
            }))
        }
    }, [searchParams])

    const fetchTourDetails = async (tourId: string) => {
        try {
            const response = await fetch(`${process.env.NEXT_PUBLIC_API_URL}/tours/${tourId}`)
            if (response.ok) {
                const tourData = await response.json()
                setTour(tourData)
            }
        } catch (error) {
            console.error('Failed to fetch tour details:', error)
        } finally {
            setLoading(false)
        }
    }

    const handleBookingSubmit = async (e: React.FormEvent) => {
        e.preventDefault()
        setStep('payment')
    }

    const handlePaymentSuccess = async (paymentIntentId: string) => {
        try {
            // Get token from localStorage or context
            const token = localStorage.getItem('authToken')
            if (!token) {
                alert('Please log in to complete your booking')
                return
            }

            const bookingData = {
                tourId: booking.tourId,
                date: booking.date,
                notes: booking.notes
            }

            const result = await createBooking(bookingData, paymentIntentId, token)
            setBookingId(result.id)
            setStep('confirmation')
        } catch (error) {
            console.error('Booking creation failed:', error)
            alert('Failed to create booking. Please contact support.')
        }
    }

    const handlePaymentError = (error: string) => {
        alert(`Payment failed: ${error}`)
        setStep('details')
    }

    if (loading) {
        return (
            <div className="min-h-screen flex items-center justify-center">
                <div className="animate-spin rounded-full h-32 w-32 border-b-2 border-blue-600"></div>
            </div>
        )
    }

    if (!tour) {
        return (
            <div className="min-h-screen flex items-center justify-center">
                <div className="text-center">
                    <h1 className="text-2xl font-bold text-gray-900 mb-4">Tour Not Found</h1>
                    <p className="text-gray-600 mb-8">The tour you&apos;re looking for doesn&apos;t exist.</p>
                    <button
                        onClick={() => router.push('/tours')}
                        className="bg-blue-600 text-white px-6 py-2 rounded-lg hover:bg-blue-700"
                    >
                        Browse Tours
                    </button>
                </div>
            </div>
        )
    }

    return (
        <div className="min-h-screen bg-gray-50">
            <div className="max-w-4xl mx-auto px-4 py-8">
                {/* Header */}
                <div className="mb-8">
                    <button
                        onClick={() => router.back()}
                        className="flex items-center text-gray-600 hover:text-gray-900 mb-4"
                    >
                        <ArrowLeft className="h-5 w-5 mr-2" />
                        Back
                    </button>
                    <h1 className="text-3xl font-bold text-gray-900">Book Your Tour</h1>
                    <p className="text-gray-600 mt-2">{tour.title}</p>
                </div>

                {/* Progress Indicator */}
                <div className="mb-8">
                    <div className="flex items-center justify-center">
                        <div className={`flex items-center ${step === 'details' ? 'text-blue-600' : step === 'payment' || step === 'confirmation' ? 'text-green-600' : 'text-gray-400'}`}>
                            <div className={`w-8 h-8 rounded-full flex items-center justify-center ${step === 'details' ? 'bg-blue-600 text-white' : step === 'payment' || step === 'confirmation' ? 'bg-green-600 text-white' : 'bg-gray-200'}`}>
                                1
                            </div>
                            <span className="ml-2">Details</span>
                        </div>
                        <div className={`w-16 h-1 mx-4 ${step === 'payment' || step === 'confirmation' ? 'bg-green-600' : 'bg-gray-200'}`}></div>
                        <div className={`flex items-center ${step === 'payment' ? 'text-blue-600' : step === 'confirmation' ? 'text-green-600' : 'text-gray-400'}`}>
                            <div className={`w-8 h-8 rounded-full flex items-center justify-center ${step === 'payment' ? 'bg-blue-600 text-white' : step === 'confirmation' ? 'bg-green-600 text-white' : 'bg-gray-200'}`}>
                                2
                            </div>
                            <span className="ml-2">Payment</span>
                        </div>
                        <div className={`w-16 h-1 mx-4 ${step === 'confirmation' ? 'bg-green-600' : 'bg-gray-200'}`}></div>
                        <div className={`flex items-center ${step === 'confirmation' ? 'text-green-600' : 'text-gray-400'}`}>
                            <div className={`w-8 h-8 rounded-full flex items-center justify-center ${step === 'confirmation' ? 'bg-green-600 text-white' : 'bg-gray-200'}`}>
                                3
                            </div>
                            <span className="ml-2">Confirmation</span>
                        </div>
                    </div>
                </div>

                {step === 'details' && (
                    <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
                        {/* Tour Summary */}
                        <div className="bg-white rounded-lg shadow-sm p-6">
                            <h2 className="text-xl font-semibold mb-4">Tour Summary</h2>
                            <div className="space-y-4">
                                <div>
                                    <h3 className="font-medium text-gray-900">{tour.title}</h3>
                                    <p className="text-gray-600 text-sm">{tour.description}</p>
                                </div>
                                <div className="flex items-center text-sm text-gray-600">
                                    <Calendar className="h-4 w-4 mr-2" />
                                    Duration: {tour.duration} hours
                                </div>
                                <div className="flex items-center text-sm text-gray-600">
                                    <Users className="h-4 w-4 mr-2" />
                                    Max Participants: {tour.maxParticipants}
                                </div>
                                <div className="text-2xl font-bold text-blue-600">
                                    ${tour.price}
                                </div>
                            </div>
                        </div>

                        {/* Booking Form */}
                        <div className="bg-white rounded-lg shadow-sm p-6">
                            <h2 className="text-xl font-semibold mb-4">Booking Details</h2>
                            <form onSubmit={handleBookingSubmit} className="space-y-4">
                                <div>
                                    <label className="block text-sm font-medium text-gray-700 mb-1">
                                        Date
                                    </label>
                                    <input
                                        type="date"
                                        value={booking.date}
                                        onChange={(e) => setBooking(prev => ({ ...prev, date: e.target.value }))}
                                        className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                                        required
                                        aria-label="Select booking date"
                                    />
                                </div>
                                <div>
                                    <label className="block text-sm font-medium text-gray-700 mb-1">
                                        Number of Participants
                                    </label>
                                    <select
                                        value={booking.participants}
                                        onChange={(e) => setBooking(prev => ({ ...prev, participants: parseInt(e.target.value) }))}
                                        className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                                        aria-label="Select number of participants"
                                    >
                                        {Array.from({ length: Math.min(tour.maxParticipants, 10) }, (_, i) => i + 1).map(num => (
                                            <option key={num} value={num}>{num}</option>
                                        ))}
                                    </select>
                                </div>
                                <div>
                                    <label className="block text-sm font-medium text-gray-700 mb-1">
                                        Special Notes (Optional)
                                    </label>
                                    <textarea
                                        value={booking.notes}
                                        onChange={(e) => setBooking(prev => ({ ...prev, notes: e.target.value }))}
                                        rows={3}
                                        className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                                        placeholder="Any special requirements or notes..."
                                    />
                                </div>
                                <div className="pt-4 border-t">
                                    <div className="flex justify-between items-center mb-4">
                                        <span className="text-lg font-medium">Total:</span>
                                        <span className="text-2xl font-bold text-blue-600">
                                            ${(tour.price * booking.participants).toFixed(2)}
                                        </span>
                                    </div>
                                    <button
                                        type="submit"
                                        className="w-full bg-blue-600 text-white py-3 px-4 rounded-lg hover:bg-blue-700 flex items-center justify-center"
                                    >
                                        <CreditCard className="h-5 w-5 mr-2" />
                                        Proceed to Payment
                                    </button>
                                </div>
                            </form>
                        </div>
                    </div>
                )}

                {step === 'payment' && (
                    <div className="max-w-md mx-auto">
                        <StripeCheckout
                            amount={tour.price * booking.participants}
                            onSuccess={handlePaymentSuccess}
                            onError={handlePaymentError}
                        />
                    </div>
                )}

                {step === 'confirmation' && (
                    <div className="text-center">
                        <div className="bg-white rounded-lg shadow-sm p-8 max-w-md mx-auto">
                            <CheckCircle className="h-16 w-16 text-green-500 mx-auto mb-4" />
                            <h2 className="text-2xl font-bold text-gray-900 mb-2">Booking Confirmed!</h2>
                            <p className="text-gray-600 mb-4">
                                Your booking has been successfully confirmed.
                            </p>
                            <div className="bg-gray-50 rounded-lg p-4 mb-6">
                                <p className="text-sm text-gray-600">Booking ID: {bookingId}</p>
                            </div>
                            <div className="space-y-2">
                                <button
                                    onClick={() => router.push('/dashboard')}
                                    className="w-full bg-blue-600 text-white py-2 px-4 rounded-lg hover:bg-blue-700"
                                >
                                    View My Bookings
                                </button>
                                <button
                                    onClick={() => router.push('/tours')}
                                    className="w-full bg-gray-200 text-gray-800 py-2 px-4 rounded-lg hover:bg-gray-300"
                                >
                                    Browse More Tours
                                </button>
                            </div>
                        </div>
                    </div>
                )}
            </div>
        </div>
    )
}
