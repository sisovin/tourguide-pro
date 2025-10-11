'use client'

import { useState, useEffect } from 'react'
import {
    useStripe,
    useElements,
    CardElement,
    Elements
} from '@stripe/react-stripe-js'
import { stripePromise, createPaymentIntent, confirmPayment, formatAmountForStripe } from './stripe'

interface StripeCheckoutProps {
    amount: number
    onSuccess: (paymentIntentId: string) => void
    onError: (error: string) => void
    disabled?: boolean
}

function StripeCheckoutForm({ amount, onSuccess, onError, disabled }: StripeCheckoutProps) {
    const stripe = useStripe()
    const elements = useElements()
    const [isProcessing, setIsProcessing] = useState(false)
    const [paymentIntentClientSecret, setPaymentIntentClientSecret] = useState<string | null>(null)

    useEffect(() => {
        // Create payment intent when component mounts
        const initializePayment = async () => {
            try {
                const paymentIntent = await createPaymentIntent(formatAmountForStripe(amount))
                setPaymentIntentClientSecret(paymentIntent.client_secret)
            } catch (error) {
                onError('Failed to initialize payment')
            }
        }

        if (amount > 0) {
            initializePayment()
        }
    }, [amount, onError])

    const handleSubmit = async (event: React.FormEvent) => {
        event.preventDefault()

        if (!stripe || !elements || !paymentIntentClientSecret) {
            return
        }

        setIsProcessing(true)

        try {
            const result = await confirmPayment(stripe, elements, paymentIntentClientSecret)

            if (result.success) {
                // Extract payment intent ID from client secret
                const paymentIntentId = paymentIntentClientSecret.split('_secret_')[0]
                onSuccess(paymentIntentId)
            } else {
                onError(result.error || 'Payment failed')
            }
        } catch (error) {
            onError('Payment processing failed')
        } finally {
            setIsProcessing(false)
        }
    }

    const cardElementOptions = {
        style: {
            base: {
                fontSize: '16px',
                color: '#424770',
                '::placeholder': {
                    color: '#aab7c4',
                },
                fontFamily: 'system-ui, -apple-system, sans-serif',
            },
            invalid: {
                color: '#9e2146',
            },
        },
    }

    return (
        <form onSubmit={handleSubmit} className="space-y-4">
            <div className="border border-gray-300 rounded-md p-4">
                <CardElement options={cardElementOptions} />
            </div>

            <button
                type="submit"
                disabled={!stripe || !elements || isProcessing || disabled || !paymentIntentClientSecret}
                className="w-full bg-blue-600 text-white py-3 px-4 rounded-md hover:bg-blue-700 disabled:bg-gray-400 disabled:cursor-not-allowed transition-colors"
            >
                {isProcessing ? (
                    <div className="flex items-center justify-center">
                        <div className="animate-spin rounded-full h-5 w-5 border-b-2 border-white mr-2"></div>
                        Processing Payment...
                    </div>
                ) : (
                    `Pay $${(amount).toFixed(2)}`
                )}
            </button>

            <div className="text-xs text-gray-500 text-center">
                Your payment information is secure and encrypted.
                This is a demo - no real charges will be made.
            </div>
        </form>
    )
}

interface StripeCheckoutWrapperProps {
    amount: number
    onSuccess: (paymentIntentId: string) => void
    onError: (error: string) => void
    disabled?: boolean
}

export function StripeCheckout({ amount, onSuccess, onError, disabled }: StripeCheckoutWrapperProps) {
    return (
        <Elements stripe={stripePromise}>
            <StripeCheckoutForm
                amount={amount}
                onSuccess={onSuccess}
                onError={onError}
                disabled={disabled}
            />
        </Elements>
    )
}
