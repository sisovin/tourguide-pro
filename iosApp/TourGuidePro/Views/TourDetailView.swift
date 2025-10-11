//
//  TourDetailView.swift
//  TourGuidePro
//
//  Created by TourGuide Pro on 10/10/25.
//

import SwiftUI
import shared

struct TourDetailView: View {
    let tour: Tour
    @State private var showingBooking = false

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 20) {
                // Image placeholder
                ZStack {
                    RoundedRectangle(cornerRadius: 12)
                        .fill(Color.gray.opacity(0.2))
                        .frame(height: 250)

                    Image(systemName: "location")
                        .font(.system(size: 60))
                        .foregroundColor(.gray)
                }
                .padding(.horizontal)

                VStack(alignment: .leading, spacing: 16) {
                    // Title and rating
                    HStack(alignment: .top) {
                        VStack(alignment: .leading, spacing: 8) {
                            Text(tour.title)
                                .font(.title)
                                .fontWeight(.bold)

                            HStack(spacing: 4) {
                                Image(systemName: "star.fill")
                                    .foregroundColor(.yellow)
                                Text(String(format: "%.1f", tour.rating))
                                    .font(.subheadline)
                                    .fontWeight(.medium)
                            }
                        }

                        Spacer()

                        VStack(alignment: .trailing) {
                            Text("$\(tour.price, specifier: "%.0f")")
                                .font(.title)
                                .fontWeight(.bold)
                                .foregroundColor(.blue)
                            Text("per person")
                                .font(.caption)
                                .foregroundColor(.secondary)
                        }
                    }

                    // Location
                    HStack(spacing: 8) {
                        Image(systemName: "location")
                            .foregroundColor(.gray)
                        Text(tour.location)
                            .font(.headline)
                    }

                    // Tour details card
                    VStack(alignment: .leading, spacing: 16) {
                        Text("Tour Details")
                            .font(.title2)
                            .fontWeight(.bold)

                        HStack(spacing: 24) {
                            VStack(alignment: .center, spacing: 8) {
                                Image(systemName: "clock")
                                    .font(.title2)
                                    .foregroundColor(.blue)
                                Text("\(tour.duration) hours")
                                    .font(.subheadline)
                                    .fontWeight(.medium)
                                Text("Duration")
                                    .font(.caption)
                                    .foregroundColor(.secondary)
                            }

                            VStack(alignment: .center, spacing: 8) {
                                Image(systemName: "person.2")
                                    .font(.title2)
                                    .foregroundColor(.blue)
                                Text("\(tour.maxParticipants)")
                                    .font(.subheadline)
                                    .fontWeight(.medium)
                                Text("Max People")
                                    .font(.caption)
                                    .foregroundColor(.secondary)
                            }

                            VStack(alignment: .center, spacing: 8) {
                                Image(systemName: "star.fill")
                                    .font(.title2)
                                    .foregroundColor(.yellow)
                                Text(String(format: "%.1f", tour.rating))
                                    .font(.subheadline)
                                    .fontWeight(.medium)
                                Text("Rating")
                                    .font(.caption)
                                    .foregroundColor(.secondary)
                            }
                        }
                    }
                    .padding()
                    .background(Color.gray.opacity(0.1))
                    .cornerRadius(12)

                    // Description
                    VStack(alignment: .leading, spacing: 12) {
                        Text("Description")
                            .font(.title2)
                            .fontWeight(.bold)

                        Text(tour.description_)
                            .font(.body)
                            .lineSpacing(4)
                    }
                    .padding()
                    .background(Color.gray.opacity(0.1))
                    .cornerRadius(12)

                    Spacer()

                    // Book now button
                    Button(action: {
                        showingBooking = true
                    }) {
                        HStack {
                            Image(systemName: "cart")
                            Text("Book Now")
                                .fontWeight(.bold)
                        }
                        .frame(maxWidth: .infinity)
                        .padding()
                        .background(Color.blue)
                        .foregroundColor(.white)
                        .cornerRadius(12)
                    }
                }
                .padding(.horizontal)
            }
        }
        .navigationTitle("Tour Details")
        .navigationBarTitleDisplayMode(.inline)
        .sheet(isPresented: $showingBooking) {
            BookingView(tour: tour)
        }
    }
}

struct TourDetailView_Previews: PreviewProvider {
    static var previews: some View {
        // Create a mock tour for preview
        let mockTour = Tour(
            id: "1",
            title: "Sample Tour",
            description: "A wonderful tour experience",
            location: "Sample City",
            price: 99.0,
            duration: 4,
            maxParticipants: 10,
            rating: 4.5,
            imageUrl: nil,
            isActive: true
        )

        NavigationView {
            TourDetailView(tour: mockTour)
        }
    }
}
