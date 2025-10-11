import { render, screen, fireEvent, waitFor } from '@testing-library/react'
import '@testing-library/jest-dom'
import BookingPage from '../app/booking/page'

// Mock Next.js router
jest.mock('next/navigation', () => ({
    useRouter: () => ({
        push: jest.fn(),
        back: jest.fn(),
    }),
    useSearchParams: () => ({
        get: jest.fn(() => '1'), // Mock tourId parameter
    }),
}))

// Mock the fetch API
global.fetch = jest.fn()

const mockTour = {
    id: '1',
    title: 'Paris City Tour',
    description: 'Explore the beautiful city of Paris',
    location: 'Paris, France',
    price: 99.99,
    duration: 4,
    maxParticipants: 10,
    rating: 4.5,
    imageUrl: null,
    isActive: true
}

describe('BookingFlow', () => {
    beforeEach(() => {
        jest.clearAllMocks()
            // Mock tour fetch
            ; (global.fetch as jest.Mock)
                .mockResolvedValueOnce({
                    ok: true,
                    json: async () => mockTour
                })
                // Mock Stripe payment intent creation
                .mockResolvedValueOnce({
                    ok: true,
                    json: async () => ({
                        id: 'pi_test_123',
                        client_secret: 'pi_test_secret_123',
                        amount: 9999,
                        currency: 'usd'
                    })
                })
    })

    test('renders booking page with tour details', async () => {
        render(<BookingPage />)

        // Check loading state
        expect(screen.getByText('Loading tour details...')).toBeInTheDocument()

        // Wait for tour to load
        await waitFor(() => {
            expect(screen.getByText('Paris City Tour')).toBeInTheDocument()
        })

        // Check tour information is displayed
        expect(screen.getByText('Paris, France')).toBeInTheDocument()
        expect(screen.getByText('$99.99')).toBeInTheDocument()
        expect(screen.getByText('4 hours')).toBeInTheDocument()
    })

    test('shows step indicators correctly', async () => {
        render(<BookingPage />)

        await waitFor(() => {
            expect(screen.getByText('Paris City Tour')).toBeInTheDocument()
        })

        // Check step indicators
        expect(screen.getByText('Details')).toBeInTheDocument()
        expect(screen.getByText('Payment')).toBeInTheDocument()
        expect(screen.getByText('Confirm')).toBeInTheDocument()
    })

    test('can navigate between steps', async () => {
        render(<BookingPage />)

        await waitFor(() => {
            expect(screen.getByText('Paris City Tour')).toBeInTheDocument()
        })

        // Start on step 1 (Details)
        expect(screen.getByText('Booking Details')).toBeInTheDocument()

        // Click continue to go to step 2
        const continueButton = screen.getByText('Review Booking')
        fireEvent.click(continueButton)

        // Should now be on step 2 (Payment)
        await waitFor(() => {
            expect(screen.getByText('Payment Information')).toBeInTheDocument()
        })

        // Click back to return to step 1
        const backButton = screen.getByText('Back')
        fireEvent.click(backButton)

        // Should be back on step 1
        expect(screen.getByText('Booking Details')).toBeInTheDocument()
    })

    test('validates required fields in details step', async () => {
        render(<BookingPage />)

        await waitFor(() => {
            expect(screen.getByText('Paris City Tour')).toBeInTheDocument()
        })

        // Try to continue without filling required fields
        const continueButton = screen.getByText('Review Booking')
        expect(continueButton).toBeDisabled()

        // Fill in date
        const dateInput = screen.getByLabelText('Select Date')
        fireEvent.change(dateInput, { target: { value: '2025-12-25' } })

        // Button should now be enabled
        expect(continueButton).not.toBeDisabled()
    })

    test('displays payment form in step 2', async () => {
        render(<BookingPage />)

        await waitFor(() => {
            expect(screen.getByText('Paris City Tour')).toBeInTheDocument()
        })

        // Go to payment step
        const continueButton = screen.getByText('Review Booking')
        fireEvent.change(screen.getByLabelText('Select Date'), { target: { value: '2025-12-25' } })
        fireEvent.click(continueButton)

        await waitFor(() => {
            expect(screen.getByText('Payment Information')).toBeInTheDocument()
        })

        // Check demo payment notice
        expect(screen.getByText('Demo Payment')).toBeInTheDocument()
        expect(screen.getByText('This is a demo application. No real payment will be processed.')).toBeInTheDocument()

        // Check price summary
        expect(screen.getByText('Tour Price')).toBeInTheDocument()
        expect(screen.getByText('$99.99')).toBeInTheDocument()
    })

    test('shows confirmation step after payment', async () => {
        render(<BookingPage />)

        await waitFor(() => {
            expect(screen.getByText('Paris City Tour')).toBeInTheDocument()
        })

        // Fill details and go to payment
        fireEvent.change(screen.getByLabelText('Select Date'), { target: { value: '2025-12-25' } })
        fireEvent.click(screen.getByText('Review Booking'))

        await waitFor(() => {
            expect(screen.getByText('Payment Information')).toBeInTheDocument()
        })

        // Complete payment (demo)
        fireEvent.click(screen.getByText('Review Booking'))

        // Should be on confirmation step
        await waitFor(() => {
            expect(screen.getByText('Review & Confirm')).toBeInTheDocument()
        })

        // Check booking summary
        expect(screen.getByText('Tour: Paris City Tour')).toBeInTheDocument()
        expect(screen.getByText('Date: 2025-12-25')).toBeInTheDocument()
        expect(screen.getByText('Total: $99.99')).toBeInTheDocument()
    })

    test('handles booking creation', async () => {
        // Mock successful booking creation
        ; (global.fetch as jest.Mock).mockResolvedValueOnce({
            ok: true,
            json: async () => ({
                id: 'booking_123',
                tourId: '1',
                userId: 'user_123',
                date: '2025-12-25',
                status: 'confirmed',
                createdAt: new Date().toISOString()
            })
        })

        render(<BookingPage />)

        await waitFor(() => {
            expect(screen.getByText('Paris City Tour')).toBeInTheDocument()
        })

        // Complete the booking flow
        fireEvent.change(screen.getByLabelText('Select Date'), { target: { value: '2025-12-25' } })
        fireEvent.click(screen.getByText('Review Booking')) // To payment
        fireEvent.click(screen.getByText('Review Booking')) // To confirmation
        fireEvent.click(screen.getByText('Confirm Booking')) // Create booking

        // Should show success
        await waitFor(() => {
            expect(screen.getByText('Booking Confirmed!')).toBeInTheDocument()
        })
    })

    test('handles booking errors', async () => {
        // Mock booking creation failure
        ; (global.fetch as jest.Mock).mockResolvedValueOnce({
            ok: false,
            status: 400,
            json: async () => ({ error: 'Booking failed' })
        })

        render(<BookingPage />)

        await waitFor(() => {
            expect(screen.getByText('Paris City Tour')).toBeInTheDocument()
        })

        // Complete the booking flow
        fireEvent.change(screen.getByLabelText('Select Date'), { target: { value: '2025-12-25' } })
        fireEvent.click(screen.getByText('Review Booking')) // To payment
        fireEvent.click(screen.getByText('Review Booking')) // To confirmation
        fireEvent.click(screen.getByText('Confirm Booking')) // Create booking

        // Should show error
        await waitFor(() => {
            expect(screen.getByText('Booking creation failed')).toBeInTheDocument()
        })
    })

    test('allows adding special requests', async () => {
        render(<BookingPage />)

        await waitFor(() => {
            expect(screen.getByText('Paris City Tour')).toBeInTheDocument()
        })

        // Find notes textarea
        const notesTextarea = screen.getByLabelText('Special Requests (Optional)')
        expect(notesTextarea).toBeInTheDocument()

        // Add notes
        fireEvent.change(notesTextarea, { target: { value: 'Please provide vegetarian options' } })

        // Complete flow and check notes are included
        fireEvent.change(screen.getByLabelText('Select Date'), { target: { value: '2025-12-25' } })
        fireEvent.click(screen.getByText('Review Booking')) // To payment
        fireEvent.click(screen.getByText('Review Booking')) // To confirmation

        // Check notes appear in summary
        expect(screen.getByText('Notes: Please provide vegetarian options')).toBeInTheDocument()
    })

    test('back button works in all steps', async () => {
        render(<BookingPage />)

        await waitFor(() => {
            expect(screen.getByText('Paris City Tour')).toBeInTheDocument()
        })

        // Test back from step 2
        fireEvent.change(screen.getByLabelText('Select Date'), { target: { value: '2025-12-25' } })
        fireEvent.click(screen.getByText('Review Booking')) // To payment

        await waitFor(() => {
            expect(screen.getByText('Payment Information')).toBeInTheDocument()
        })

        fireEvent.click(screen.getByText('Back'))
        expect(screen.getByText('Booking Details')).toBeInTheDocument()

        // Test back from step 3
        fireEvent.click(screen.getByText('Review Booking')) // To payment
        fireEvent.click(screen.getByText('Review Booking')) // To confirmation

        await waitFor(() => {
            expect(screen.getByText('Review & Confirm')).toBeInTheDocument()
        })

        fireEvent.click(screen.getByText('Back'))
        expect(screen.getByText('Payment Information')).toBeInTheDocument()
    })
})
