//
//  TourListView.swift
//  TourGuidePro
//
//  Created by TourGuide Pro on 10/10/25.
//

import SwiftUI
import shared

struct TourListView: View {
    @StateObject private var viewModel = TourListViewModel()
    @State private var searchText = ""
    @State private var locationFilter = ""

    var body: some View {
        NavigationView {
            VStack {
                // Search and Filter
                VStack(spacing: 12) {
                    HStack {
                        Image(systemName: "magnifyingglass")
                            .foregroundColor(.gray)
                        TextField("Search tours...", text: $searchText)
                            .textFieldStyle(RoundedBorderTextFieldStyle())
                    }
                    .padding(.horizontal)

                    HStack {
                        Image(systemName: "location")
                            .foregroundColor(.gray)
                        TextField("Filter by location...", text: $locationFilter)
                            .textFieldStyle(RoundedBorderTextFieldStyle())
                    }
                    .padding(.horizontal)
                }
                .padding(.vertical)

                // Content
                if viewModel.isLoading {
                    ProgressView("Loading tours...")
                        .frame(maxWidth: .infinity, maxHeight: .infinity)
                } else if let error = viewModel.error {
                    VStack(spacing: 16) {
                        Text("Error")
                            .font(.title)
                        Text(error)
                            .foregroundColor(.red)
                            .multilineTextAlignment(.center)
                        Button("Retry") {
                            viewModel.loadTours()
                        }
                        .buttonStyle(.borderedProminent)
                    }
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
                    .padding()
                } else {
                    ScrollView {
                        LazyVStack(spacing: 16) {
                            ForEach(viewModel.tours, id: \.id) { tour in
                                NavigationLink(destination: TourDetailView(tour: tour)) {
                                    TourCard(tour: tour)
                                }
                                .buttonStyle(PlainButtonStyle())
                            }
                        }
                        .padding(.horizontal)
                    }
                }
            }
            .navigationTitle("TourGuide Pro")
            .onAppear {
                viewModel.loadTours()
            }
            .onChange(of: searchText) { _ in
                viewModel.updateSearch(searchText)
            }
            .onChange(of: locationFilter) { _ in
                viewModel.updateLocationFilter(locationFilter)
            }
        }
    }
}

struct TourCard: View {
    let tour: Tour

    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            // Image placeholder
            ZStack {
                RoundedRectangle(cornerRadius: 12)
                    .fill(Color.gray.opacity(0.2))
                    .frame(height: 150)

                Image(systemName: "location")
                    .font(.system(size: 40))
                    .foregroundColor(.gray)
            }

            VStack(alignment: .leading, spacing: 8) {
                Text(tour.title)
                    .font(.headline)
                    .fontWeight(.bold)
                    .lineLimit(2)

                Text(tour.description_)
                    .font(.subheadline)
                    .foregroundColor(.secondary)
                    .lineLimit(2)

                HStack {
                    Image(systemName: "location")
                        .foregroundColor(.gray)
                    Text(tour.location)
                        .font(.subheadline)
                        .foregroundColor(.secondary)
                }

                HStack {
                    HStack(spacing: 4) {
                        Image(systemName: "clock")
                            .foregroundColor(.gray)
                        Text("\(tour.duration) hours")
                            .font(.subheadline)
                            .foregroundColor(.secondary)
                    }

                    Spacer()

                    HStack(spacing: 4) {
                        Image(systemName: "person.2")
                            .foregroundColor(.gray)
                        Text("Max \(tour.maxParticipants)")
                            .font(.subheadline)
                            .foregroundColor(.secondary)
                    }
                }

                HStack {
                    HStack(spacing: 4) {
                        Image(systemName: "star.fill")
                            .foregroundColor(.yellow)
                        Text(String(format: "%.1f", tour.rating))
                            .font(.subheadline)
                            .fontWeight(.medium)
                    }

                    Spacer()

                    Text("$\(tour.price, specifier: "%.0f")")
                        .font(.title3)
                        .fontWeight(.bold)
                        .foregroundColor(.blue)
                }
            }
        }
        .padding()
        .background(Color.white)
        .cornerRadius(12)
        .shadow(radius: 2)
    }
}

class TourListViewModel: ObservableObject {
    @Published var tours: [Tour] = []
    @Published var isLoading = false
    @Published var error: String?

    private let apiClient = ApiClient(baseUrl: "http://localhost:8080")

    func loadTours() {
        isLoading = true
        error = nil

        // Note: In a real app, you'd handle async properly with Swift Concurrency
        // For now, this is a simplified version
        DispatchQueue.global().async {
            do {
                let toursList = try self.apiClient.getTours(search: nil, location: nil)
                DispatchQueue.main.async {
                    self.tours = toursList
                    self.isLoading = false
                }
            } catch {
                DispatchQueue.main.async {
                    self.error = "Failed to load tours: \(error.localizedDescription)"
                    self.isLoading = false
                }
            }
        }
    }

    func updateSearch(_ search: String) {
        // In a real implementation, you'd debounce this and call the API
        // For now, just filter locally
        loadTours()
    }

    func updateLocationFilter(_ location: String) {
        // In a real implementation, you'd call the API with filters
        // For now, just reload
        loadTours()
    }
}

struct TourListView_Previews: PreviewProvider {
    static var previews: some View {
        TourListView()
    }
}
