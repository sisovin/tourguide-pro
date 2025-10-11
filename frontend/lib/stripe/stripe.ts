import { loadStripe, Stripe, StripeElements, StripeCardElement } from '@stripe/stripe-js'

// Initialize Stripe with your publishable key
// In production, this should come from environment variables
const stripePromise = loadStripe(process.env.NEXT_PUBLIC_STRIPE_PUBLISHABLE_KEY || 'pk_test_demo_key')

export { stripePromise }

// Export the StripeCheckout component
export { StripeCheckout } from './StripeCheckout'

// Types for our booking flow
export interface PaymentIntent {
    id: string
    client_secret: string
    amount: number
    currency: string
}

export interface BookingData {
    tourId: string
    date: string
    notes?: string
}

export interface BookingResponse {
    id: string
    tourId: string
    userId: string
    date: string
    status: string
    paymentId: string
    createdAt: string
}

// Create a payment intent on the backend
export const createPaymentIntent = async (amount: number): Promise<PaymentIntent> => {
    const response = await fetch('http://localhost:8080/payments/create-intent', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify({ amount }),
    })

    if (!response.ok) {
        throw new Error('Failed to create payment intent')
    }

    return response.json()
}

// Confirm the payment with Stripe
export const confirmPayment = async (
    stripe: Stripe,
    elements: StripeElements,
    paymentIntentClientSecret: string
): Promise<{ success: boolean; error?: string }> => {
    const cardElement = elements.getElement('card')

    if (!cardElement) {
        return { success: false, error: 'Card element not found' }
    }

    const { error, paymentIntent } = await stripe.confirmCardPayment(
        paymentIntentClientSecret,
        {
            payment_method: {
                card: cardElement,
            },
        }
    )

    if (error) {
        return { success: false, error: error.message }
    }

    if (paymentIntent?.status === 'succeeded') {
        return { success: true }
    }

    return { success: false, error: 'Payment failed' }
}

// Create a booking after successful payment
export const createBooking = async (
    bookingData: BookingData,
    paymentIntentId: string,
    token: string
): Promise<BookingResponse> => {
    const response = await fetch('http://localhost:8080/bookings', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${token}`,
        },
        body: JSON.stringify({
            ...bookingData,
            paymentId: paymentIntentId,
        }),
    })

    if (!response.ok) {
        throw new Error('Failed to create booking')
    }

    return response.json()
}

// Utility function to format amount for Stripe (convert to cents)
export const formatAmountForStripe = (amount: number): number => {
    return Math.round(amount * 100)
}

// Utility function to format amount for display
export const formatAmountForDisplay = (amount: number): string => {
    return (amount / 100).toFixed(2)
}
