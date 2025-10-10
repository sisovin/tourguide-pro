import type { Metadata } from 'next'
import './globals.css'

export const metadata: Metadata = {
    title: 'TourGuide Pro',
    description: 'Comprehensive tour guidance services',
}

export default function RootLayout({
    children,
}: {
    children: React.ReactNode
}) {
    return (
        <html lang="en">
            <body className="antialiased">
                {children}
            </body>
        </html>
    )
}
