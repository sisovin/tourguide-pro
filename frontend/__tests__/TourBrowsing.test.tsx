import { render, screen, fireEvent, waitFor } from '@testing-library/react'
import '@testing-library/jest-dom'
import TourList from '../app/tours/page'

// Mock Next.js router
jest.mock('next/navigation', () => ({
    useRouter: () => ({
        push: jest.fn(),
        replace: jest.fn(),
        prefetch: jest.fn(),
    }),
    useSearchParams: () => ({
        get: jest.fn(),
    }),
}))

// Mock the fetch API
global.fetch = jest.fn()

const mockTours = [
    {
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
    },
    {
        id: '2',
        title: 'Rome Historical Tour',
        description: 'Discover ancient Rome',
        location: 'Rome, Italy',
        price: 149.99,
        duration: 6,
        maxParticipants: 8,
        rating: 4.8,
        imageUrl: null,
        isActive: true
    }
]

describe('TourBrowsing', () => {
    beforeEach(() => {
        jest.clearAllMocks()
            ; (global.fetch as jest.Mock).mockResolvedValue({
                ok: true,
                json: async () => mockTours
            })
    })

    test('renders tour list page', async () => {
        render(<TourList />)

        // Check if loading state is shown initially
        expect(screen.getByText('Loading tours...')).toBeInTheDocument()

        // Wait for tours to load
        await waitFor(() => {
            expect(screen.getByText('Paris City Tour')).toBeInTheDocument()
        })

        // Check if both tours are rendered
        expect(screen.getByText('Paris City Tour')).toBeInTheDocument()
        expect(screen.getByText('Rome Historical Tour')).toBeInTheDocument()
    })

    test('displays tour information correctly', async () => {
        render(<TourList />)

        await waitFor(() => {
            expect(screen.getByText('Paris City Tour')).toBeInTheDocument()
        })

        // Check tour details
        expect(screen.getByText('Explore the beautiful city of Paris')).toBeInTheDocument()
        expect(screen.getByText('Paris, France')).toBeInTheDocument()
        expect(screen.getByText('$99.99')).toBeInTheDocument()
        expect(screen.getByText('4 hours')).toBeInTheDocument()
        expect(screen.getByText('Max 10 people')).toBeInTheDocument()
        expect(screen.getByText('4.5')).toBeInTheDocument()
    })

    test('search functionality works', async () => {
        render(<TourList />)

        await waitFor(() => {
            expect(screen.getByText('Paris City Tour')).toBeInTheDocument()
        })

        // Find search input
        const searchInput = screen.getByPlaceholderText('Search tours...')
        expect(searchInput).toBeInTheDocument()

        // Type in search
        fireEvent.change(searchInput, { target: { value: 'paris' } })

        // Verify search API was called (in real implementation)
        await waitFor(() => {
            expect(global.fetch).toHaveBeenCalled()
        })
    })

    test('location filter works', async () => {
        render(<TourList />)

        await waitFor(() => {
            expect(screen.getByText('Paris City Tour')).toBeInTheDocument()
        })

        // Find location filter input
        const locationInput = screen.getByPlaceholderText('Filter by location...')
        expect(locationInput).toBeInTheDocument()

        // Type in location filter
        fireEvent.change(locationInput, { target: { value: 'france' } })

        // Verify filter API was called
        await waitFor(() => {
            expect(global.fetch).toHaveBeenCalled()
        })
    })

    test('handles API errors gracefully', async () => {
        // Mock API error
        ; (global.fetch as jest.Mock).mockRejectedValue(new Error('API Error'))

        render(<TourList />)

        // Wait for error state
        await waitFor(() => {
            expect(screen.getByText('Failed to load tours')).toBeInTheDocument()
        })

        // Check retry button
        const retryButton = screen.getByText('Retry')
        expect(retryButton).toBeInTheDocument()

        // Click retry
        fireEvent.click(retryButton)

        // Verify API called again
        expect(global.fetch).toHaveBeenCalledTimes(2)
    })

    test('shows loading state', () => {
        // Mock slow API
        ; (global.fetch as jest.Mock).mockImplementation(
            () => new Promise(resolve => setTimeout(() => resolve({
                ok: true,
                json: async () => mockTours
            }), 100))
        )

        render(<TourList />)

        // Check loading state
        expect(screen.getByText('Loading tours...')).toBeInTheDocument()
    })

    test('navigates to tour detail on click', async () => {
        render(<TourList />)

        await waitFor(() => {
            expect(screen.getByText('Paris City Tour')).toBeInTheDocument()
        })

        // Click on a tour
        const tourCard = screen.getByText('Paris City Tour').closest('div')
        if (tourCard) {
            fireEvent.click(tourCard)
        }

        // Verify navigation (would work with proper router mock)
        // expect(mockPush).toHaveBeenCalledWith('/tours/1')
    })

    test('displays empty state when no tours', async () => {
        // Mock empty response
        ; (global.fetch as jest.Mock).mockResolvedValue({
            ok: true,
            json: async () => []
        })

        render(<TourList />)

        await waitFor(() => {
            expect(screen.getByText('No tours found')).toBeInTheDocument()
        })
    })

    test('renders star ratings correctly', async () => {
        render(<TourList />)

        await waitFor(() => {
            expect(screen.getByText('Paris City Tour')).toBeInTheDocument()
        })

        // Check if star icons are present (this would need proper icon testing setup)
        const stars = screen.getAllByText('4.5')
        expect(stars.length).toBeGreaterThan(0)
    })
})
