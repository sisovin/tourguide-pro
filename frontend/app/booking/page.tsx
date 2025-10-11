'use client'

import { Suspense } from 'react'
import { BookingPageContent } from '@/app/booking/BookingPageContent'

export default function BookingPage() {
    return (
        <Suspense fallback={<div>Loading...</div>}>
            <BookingPageContent />
        </Suspense>
    )
}
