//
//  GuideDashboardView.swift
//  TourGuidePro
//
//  Created by TourGuide Pro on 10/11/25.
//

import SwiftUI

struct GuideDashboardView: View {
    @StateObject private var viewModel = GuideDashboardViewModel()
    @State private var showingCreateTour = false

    var body: some View {
        NavigationView {
            ZStack {
                Color.gray.opacity(0.1)
                    .edgesIgnoringSafeArea(.all)

                VStack(spacing: 0) {
                    // Stats Cards
                    ScrollView(.horizontal, showsIndicators: false) {
                        HStack(spacing: 16) {
                            StatCard(
                                title: "Total Tours",
                                value: "\(viewModel.tours.count)",
                                icon: "map.fill",
                                color: .blue
                            )

                            StatCard(
                                title: "Active Tours",
                                value: "\(viewModel.tours.filter { $0.isActive }.count)",
                                icon: "checkmark.circle.fill",
                                color: .green
                            )

                            StatCard(
                                title: "Avg Price",
                                value: viewModel.averagePrice,
                                icon: "dollarsign.circle.fill",
                                color: .purple
                            )

                            StatCard(
                                title: "Avg Duration",
                                value: viewModel.averageDuration,
                                icon: "clock.fill",
                                color: .orange
                            )
                        }
                        .padding(.horizontal)
                        .padding(.vertical, 8)
                    }

                    // Tours List
                    if viewModel.isLoading {
                        ProgressView("Loading tours...")
                            .frame(maxWidth: .infinity, maxHeight: .infinity)
                    } else if viewModel.tours.isEmpty {
                        VStack(spacing: 16) {
                            Image(systemName: "map")
                                .font(.system(size: 48))
                                .foregroundColor(.gray)

                            Text("No tours yet")
                                .font(.title2)
                                .foregroundColor(.gray)

                            Text("Create your first tour to get started")
                                .foregroundColor(.gray)

                            Button(action: {
                                showingCreateTour = true
                            }) {
                                Text("Create Tour")
                                    .fontWeight(.semibold)
                                    .foregroundColor(.white)
                                    .padding(.horizontal, 24)
                                    .padding(.vertical, 12)
                                    .background(Color.blue)
                                    .cornerRadius(8)
                            }
                        }
                        .frame(maxWidth: .infinity, maxHeight: .infinity)
                    } else {
                        List(viewModel.tours) { tour in
                            TourRowView(tour: tour, viewModel: viewModel)
                        }
                        .listStyle(PlainListStyle())
                    }
                }
            }
            .navigationTitle("Guide Dashboard")
            .navigationBarItems(trailing:
                Button(action: {
                    showingCreateTour = true
                }) {
                    Image(systemName: "plus")
                        .font(.title2)
                }
            )
            .sheet(isPresented: $showingCreateTour) {
                CreateTourView(viewModel: CreateTourViewModel(), onTourCreated: {
                    viewModel.loadTours()
                    showingCreateTour = false
                })
            }
            .alert(item: $viewModel.errorMessage) { error in
                Alert(
                    title: Text("Error"),
                    message: Text(error.message),
                    dismissButton: .default(Text("OK"))
                )
            }
            .onAppear {
                viewModel.loadTours()
            }
        }
    }
}

struct StatCard: View {
    let title: String
    let value: String
    let icon: String
    let color: Color

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            HStack {
                Image(systemName: icon)
                    .foregroundColor(color)
                    .font(.title2)

                Spacer()

                Text(value)
                    .font(.title)
                    .fontWeight(.bold)
                    .foregroundColor(color)
            }

            Text(title)
                .font(.caption)
                .foregroundColor(.gray)
        }
        .padding()
        .background(Color.white)
        .cornerRadius(12)
        .shadow(color: Color.black.opacity(0.1), radius: 4, x: 0, y: 2)
        .frame(width: 140, height: 80)
    }
}

struct TourRowView: View {
    let tour: Tour
    let viewModel: GuideDashboardViewModel

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            HStack {
                VStack(alignment: .leading, spacing: 4) {
                    Text(tour.title)
                        .font(.headline)

                    Text(tour.location)
                        .font(.subheadline)
                        .foregroundColor(.gray)

                    HStack(spacing: 12) {
                        Label("\(tour.duration)h", systemImage: "clock")
                        Label("Max \(tour.maxParticipants)", systemImage: "person.2")
                        Text("$\(String(format: "%.2f", tour.price))")
                            .fontWeight(.semibold)
                    }
                    .font(.caption)
                    .foregroundColor(.gray)
                }

                Spacer()

                VStack(alignment: .trailing, spacing: 8) {
                    // Status toggle
                    Button(action: {
                        viewModel.toggleTourStatus(tour)
                    }) {
                        Text(tour.isActive ? "Active" : "Inactive")
                            .font(.caption)
                            .padding(.horizontal, 8)
                            .padding(.vertical, 4)
                            .background(tour.isActive ? Color.green.opacity(0.2) : Color.red.opacity(0.2))
                            .foregroundColor(tour.isActive ? .green : .red)
                            .cornerRadius(12)
                    }

                    // Action buttons
                    HStack(spacing: 8) {
                        Button(action: {
                            // Navigate to edit
                        }) {
                            Image(systemName: "pencil")
                                .foregroundColor(.blue)
                        }

                        Button(action: {
                            viewModel.deleteTour(tour)
                        }) {
                            Image(systemName: "trash")
                                .foregroundColor(.red)
                        }
                    }
                }
            }

            // Multimedia preview
            if !tour.multimedia.isEmpty {
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 8) {
                        ForEach(tour.multimedia.prefix(3), id: \.self) { url in
                            AsyncImage(url: URL(string: url)) { image in
                                image
                                    .resizable()
                                    .scaledToFill()
                                    .frame(width: 60, height: 60)
                                    .cornerRadius(8)
                                    .clipped()
                            } placeholder: {
                                Rectangle()
                                    .fill(Color.gray.opacity(0.3))
                                    .frame(width: 60, height: 60)
                                    .cornerRadius(8)
                            }
                        }

                        if tour.multimedia.count > 3 {
                            Text("+\(tour.multimedia.count - 3)")
                                .font(.caption)
                                .foregroundColor(.gray)
                                .frame(width: 60, height: 60)
                                .background(Color.gray.opacity(0.2))
                                .cornerRadius(8)
                        }
                    }
                }
            }
        }
        .padding()
        .background(Color.white)
        .cornerRadius(12)
        .shadow(color: Color.black.opacity(0.05), radius: 4, x: 0, y: 2)
        .padding(.horizontal)
        .padding(.vertical, 4)
    }
}

struct GuideDashboardView_Previews: PreviewProvider {
    static var previews: some View {
        GuideDashboardView()
    }
}
