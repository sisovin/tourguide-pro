import Link from 'next/link'

export default function HomePage() {
    return (
        <div className="min-h-screen bg-gradient-to-br from-blue-50 to-indigo-100">
            <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-20">
                <div className="text-center">
                    <h1 className="text-5xl font-bold text-gray-900 mb-6">
                        Welcome to TourGuide Pro
                    </h1>
                    <p className="text-xl text-gray-600 mb-8 max-w-2xl mx-auto">
                        Discover amazing tours around the world. Book unforgettable experiences
                        with our comprehensive tour platform.
                    </p>
                    <div className="space-x-4">
                        <Link
                            href="/tours"
                            className="bg-blue-600 text-white px-8 py-3 rounded-lg font-medium hover:bg-blue-700 transition-colors"
                        >
                            Explore Tours
                        </Link>
                        <Link
                            href="/tours"
                            className="bg-white text-blue-600 px-8 py-3 rounded-lg font-medium border border-blue-600 hover:bg-blue-50 transition-colors"
                        >
                            View All Tours
                        </Link>
                    </div>
                </div>

                <div className="mt-20 grid grid-cols-1 md:grid-cols-3 gap-8">
                    <div className="bg-white rounded-lg shadow-sm p-6 text-center">
                        <div className="text-3xl mb-4">🗺️</div>
                        <h3 className="text-lg font-semibold mb-2">Explore Destinations</h3>
                        <p className="text-gray-600">Discover tours in amazing locations around the world</p>
                    </div>
                    <div className="bg-white rounded-lg shadow-sm p-6 text-center">
                        <div className="text-3xl mb-4">💳</div>
                        <h3 className="text-lg font-semibold mb-2">Easy Booking</h3>
                        <p className="text-gray-600">Simple and secure booking process with instant confirmation</p>
                    </div>
                    <div className="bg-white rounded-lg shadow-sm p-6 text-center">
                        <div className="text-3xl mb-4">⭐</div>
                        <h3 className="text-lg font-semibold mb-2">Quality Guaranteed</h3>
                        <p className="text-gray-600">All tours are verified and reviewed by real travelers</p>
                    </div>
                </div>
            </div>
        </div>
    )
}
