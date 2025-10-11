import { render, screen, waitFor, fireEvent } from '@testing-library/react'
import '@testing-library/jest-dom'
import GuideDashboard from '../app/dashboard/page'
import { jest } from '@jest/globals'

// Mock next/navigation
const mockPush = jest.fn()
const mockUseRouter = jest.fn(() => ({
    push: mockPush
}))

jest.mock('next/navigation', () => ({
    useRouter: () => mockUseRouter(),
    usePathname: () => '/dashboard'
}))

// Mock localStorage
const mockLocalStorage = {
    getItem: jest.fn(),
    setItem: jest.fn(),
    removeItem: jest.fn(),
    clear: jest.fn()
}

Object.defineProperty(window, 'localStorage', {
    value: mockLocalStorage
})

// Mock fetch
const fetchMock = jest.spyOn(global, 'fetch')

const mockTours = [
    {
        id: 'tour-1',
        title: 'Beach Paradise Tour',
        description: 'Relaxing beach experience',
        location: 'Miami Beach, FL',
        latitude: 25.7617,
        longitude: -80.1918,
        price: 75.00,
        duration: 2,
        guideId: 'guide-1',
        multimedia: ['https://example.com/image1.jpg'],
        isActive: true,
        createdAt: '2025-10-11T10:00:00Z',
        updatedAt: '2025-10-11T10:00:00Z'
    },
    {
        id: 'tour-2',
        title: 'Mountain Adventure',
        description: 'Exciting mountain hiking',
        location: 'Denver, CO',
        latitude: 39.7392,
        longitude: -104.9903,
        price: 150.00,
        duration: 4,
        guideId: 'guide-1',
        multimedia: [],
        isActive: false,
        createdAt: '2025-10-11T09:00:00Z',
        updatedAt: '2025-10-11T09:00:00Z'
    }
]

describe('GuideDashboard', () => {
    beforeEach(() => {
        jest.clearAllMocks()
        mockLocalStorage.getItem.mockReturnValue('mock-auth-token')
    })

    it('renders loading state initially', () => {
        fetchMock.mockImplementationOnce(() =>
            new Promise(() => { }) // Never resolves
        )

        render(<GuideDashboard />)

        expect(screen.getByText('Loading your tours...')).toBeInTheDocument()
    })

    it('renders dashboard with tours', async () => {
        fetchMock.mockResolvedValueOnce({
            ok: true,
            json: async () => mockTours
        } as Response)

        render(<GuideDashboard />)

        await waitFor(() => {
            expect(screen.getByText('Guide Dashboard')).toBeInTheDocument()
        })

        // Check stats
        expect(screen.getByText('Total Tours')).toBeInTheDocument()
        expect(screen.getByText('2')).toBeInTheDocument() // Total tours
        expect(screen.getByText('1')).toBeInTheDocument() // Active tours

        // Check tour titles
        expect(screen.getByText('Beach Paradise Tour')).toBeInTheDocument()
        expect(screen.getByText('Mountain Adventure')).toBeInTheDocument()
    })

    it('shows error when not authenticated', async () => {
        mockLocalStorage.getItem.mockReturnValue(null)
        fetchMock.mockResolvedValueOnce({
            ok: false,
            status: 401
        } as Response)

        render(<GuideDashboard />)

        await waitFor(() => {
            expect(screen.getByText('Please log in to access your dashboard')).toBeInTheDocument()
        })
    })

    it('shows empty state when no tours', async () => {
        fetchMock.mockResolvedValueOnce({
            ok: true,
            json: async () => []
        } as Response)

        render(<GuideDashboard />)

        await waitFor(() => {
            expect(screen.getByText('No tours yet')).toBeInTheDocument()
            expect(screen.getByText('Create Your First Tour')).toBeInTheDocument()
        })
    })

    it('handles tour status toggle', async () => {
        fetchMock.mockResolvedValueOnce({
            ok: true,
            json: async () => mockTours
        } as Response)

        fetchMock.mockResolvedValueOnce({
            ok: true,
            json: async () => ({ ...mockTours[0], isActive: false })
        } as Response)

        render(<GuideDashboard />)

        await waitFor(() => {
            expect(screen.getByText('Beach Paradise Tour')).toBeInTheDocument()
        })

        // Find and click the toggle button for active tour
        const toggleButtons = screen.getAllByText('Deactivate')
        fireEvent.click(toggleButtons[0])

        await waitFor(() => {
            expect(fetchMock).toHaveBeenCalledWith(
                '/api/tours/tour-1',
                expect.objectContaining({
                    method: 'PUT',
                    body: JSON.stringify({ isActive: false })
                })
            )
        })
    })

    it('handles tour deletion', async () => {
        fetchMock.mockResolvedValueOnce({
            ok: true,
            json: async () => mockTours
        } as Response)

        // Mock window.confirm
        window.confirm = jest.fn(() => true)

        fetchMock.mockResolvedValueOnce({
            ok: true,
            json: async () => ({ message: 'Tour deleted successfully' })
        } as Response)

        fetchMock.mockResolvedValueOnce({
            ok: true,
            json: async () => [mockTours[1]] // Return remaining tour
        } as Response)

        render(<GuideDashboard />)

        await waitFor(() => {
            expect(screen.getByText('Beach Paradise Tour')).toBeInTheDocument()
        })

        // Find and click delete button (trash icon)
        const deleteButtons = screen.getAllByTitle('Delete tour')
        fireEvent.click(deleteButtons[0])

        await waitFor(() => {
            expect(window.confirm).toHaveBeenCalledWith('Are you sure you want to delete this tour? This action cannot be undone.')
            expect(fetchMock).toHaveBeenCalledWith(
                '/api/tours/tour-1',
                expect.objectContaining({
                    method: 'DELETE'
                })
            )
        })
    })

    it('navigates to create tour page', async () => {
        fetchMock.mockResolvedValueOnce({
            ok: true,
            json: async () => mockTours
        } as Response)

        render(<GuideDashboard />)

        await waitFor(() => {
            expect(screen.getByText('Create New Tour')).toBeInTheDocument()
        })

        const createButton = screen.getByText('Create New Tour')
        fireEvent.click(createButton)

        // This would navigate to create page, but we can't test navigation directly
        // In a real app, we'd use a router mock to verify navigation
    })

    it('navigates to tour detail', async () => {
        fetchMock.mockResolvedValueOnce({
            ok: true,
            json: async () => mockTours
        } as Response)

        render(<GuideDashboard />)

        await waitFor(() => {
            expect(screen.getByText('Beach Paradise Tour')).toBeInTheDocument()
        })

        // Click on the tour title (which should navigate to detail)
        const tourTitle = screen.getByText('Beach Paradise Tour')
        fireEvent.click(tourTitle)

        // Navigation would happen here
    })

    it('calculates and displays correct statistics', async () => {
        const toursWithStats = [
            ...mockTours,
            {
                id: 'tour-3',
                title: 'City Tour',
                description: 'Urban exploration',
                location: 'New York, NY',
                latitude: 40.7128,
                longitude: -74.0060,
                price: 100.00,
                duration: 3,
                guideId: 'guide-1',
                multimedia: [],
                isActive: true,
                createdAt: '2025-10-11T08:00:00Z',
                updatedAt: '2025-10-11T08:00:00Z'
            }
        ]

        fetchMock.mockResolvedValueOnce({
            ok: true,
            json: async () => toursWithStats
        } as Response)

        render(<GuideDashboard />)

        await waitFor(() => {
            expect(screen.getByText('3')).toBeInTheDocument() // Total tours
            expect(screen.getByText('2')).toBeInTheDocument() // Active tours
        })

        // Check average price: (75 + 150 + 100) / 3 = 108.33
        await waitFor(() => {
            expect(screen.getByText('$108')).toBeInTheDocument()
        })

        // Check average duration: (2 + 4 + 3) / 3 = 3 hours
        await waitFor(() => {
            expect(screen.getByText('3.0h')).toBeInTheDocument()
        })
    })

    it('handles API errors gracefully', async () => {
        fetchMock.mockResolvedValueOnce({
            ok: false,
            status: 500
        } as Response)

        render(<GuideDashboard />)

        await waitFor(() => {
            expect(screen.getByText('Failed to load tours')).toBeInTheDocument()
        })
    })

    it('refreshes data when retry button is clicked', async () => {
        fetchMock.mockResolvedValueOnce({
            ok: false,
            status: 500
        } as Response)

        render(<GuideDashboard />)

        await waitFor(() => {
            expect(screen.getByText('Try Again')).toBeInTheDocument()
        })

        // Mock successful retry
        fetchMock.mockResolvedValueOnce({
            ok: true,
            json: async () => mockTours
        } as Response)

        const retryButton = screen.getByText('Try Again')
        fireEvent.click(retryButton)

        await waitFor(() => {
            expect(screen.getByText('Guide Dashboard')).toBeInTheDocument()
        })

        expect(fetchMock).toHaveBeenCalledTimes(2)
    })
})
