//
//  BookingView.swift
//  TourGuidePro
//
//  Created by TourGuide Pro on 10/10/25.
//

import SwiftUI
import shared

struct BookingView: View {
    let tour: Tour
    @Environment(\.dismiss) private var dismiss
    @StateObject private var viewModel = BookingViewModel()

    @State private var selectedDate = Date()
    @State private var notes = ""
    @State private var currentStep = 1
    @State private var showingConfirmation = false

    var body: some View {
        NavigationView {
            VStack {
                // Progress indicator
                ProgressView(value: Double(currentStep), total: 3)
                    .padding(.horizontal)
                    .padding(.top)

                // Step indicators
                HStack(spacing: 0) {
                    StepView(title: "Details", isCompleted: currentStep >= 1, isActive: currentStep == 1)
                    Spacer()
                    StepView(title: "Payment", isCompleted: currentStep >= 2, isActive: currentStep == 2)
                    Spacer()
                    StepView(title: "Confirm", isCompleted: currentStep >= 3, isActive: currentStep == 3)
                }
                .padding(.horizontal)

                // Tour summary
                VStack(alignment: .leading, spacing: 8) {
                    Text(tour.title)
                        .font(.headline)
                        .fontWeight(.bold)
                    Text(tour.location)
                        .foregroundColor(.secondary)
                    HStack {
                        Spacer()
                        Text("$\(tour.price, specifier: "%.0f")")
                            .font(.title2)
                            .fontWeight(.bold)
                            .foregroundColor(.blue)
                    }
                }
                .padding()
                .background(Color.gray.opacity(0.1))
                .cornerRadius(8)
                .padding(.horizontal)

                // Step content
                ScrollView {
                    VStack(spacing: 20) {
                        switch currentStep {
                        case 1:
                            bookingDetailsStep()
                        case 2:
                            paymentStep()
                        case 3:
                            confirmationStep()
                        default:
                            EmptyView()
                        }
                    }
                    .padding()
                }

                // Navigation buttons
                HStack(spacing: 16) {
                    if currentStep > 1 {
                        Button("Back") {
                            withAnimation {
                                currentStep -= 1
                            }
                        }
                        .buttonStyle(.bordered)
                    }

                    Spacer()

                    if currentStep < 3 {
                        Button("Continue") {
                            withAnimation {
                                currentStep += 1
                            }
                        }
                        .buttonStyle(.borderedProminent)
                        .disabled(currentStep == 1 && !isDetailsValid)
                    } else {
                        Button("Confirm Booking") {
                            viewModel.createBooking(
                                tourId: tour.id,
                                date: formatDate(selectedDate),
                                notes: notes.isEmpty ? nil : notes,
                                token: "demo-token" // In real app, get from auth
                            )
                        }
                        .buttonStyle(.borderedProminent)
                        .disabled(viewModel.isLoading)
                    }
                }
                .padding()
            }
            .navigationTitle("Book Tour")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    Button("Cancel") {
                        dismiss()
                    }
                }
            }
            .alert("Booking Confirmed!", isPresented: $showingConfirmation) {
                Button("OK") {
                    dismiss()
                }
            } message: {
                Text("Your booking has been successfully created.")
            }
            .onChange(of: viewModel.booking) { booking in
                if booking != nil {
                    showingConfirmation = true
                }
            }
        }
    }

    private var isDetailsValid: Bool {
        return true // For now, just allow any date
    }

    private func formatDate(_ date: Date) -> String {
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd"
        return formatter.string(from: date)
    }

    @ViewBuilder
    private func bookingDetailsStep() -> some View {
        VStack(alignment: .leading, spacing: 16) {
            Text("Booking Details")
                .font(.title2)
                .fontWeight(.bold)

            DatePicker(
                "Select Date",
                selection: $selectedDate,
                in: Date()...,
                displayedComponents: .date
            )

            VStack(alignment: .leading, spacing: 8) {
                Text("Special Requests (Optional)")
                    .font(.subheadline)
                    .fontWeight(.medium)

                TextEditor(text: $notes)
                    .frame(height: 100)
                    .padding(8)
                    .background(Color.gray.opacity(0.1))
                    .cornerRadius(8)
                    .overlay(
                        RoundedRectangle(cornerRadius: 8)
                            .stroke(Color.gray.opacity(0.2), lineWidth: 1)
                    )
            }
        }
    }

    @ViewBuilder
    private func paymentStep() -> some View {
        VStack(alignment: .leading, spacing: 16) {
            Text("Payment Information")
                .font(.title2)
                .fontWeight(.bold)

            // Demo payment notice
            VStack(alignment: .leading, spacing: 12) {
                HStack {
                    Image(systemName: "info.circle")
                        .foregroundColor(.orange)
                    Text("Demo Payment")
                        .font(.subheadline)
                        .fontWeight(.medium)
                        .foregroundColor(.orange)
                }

                Text("This is a demo application. No real payment will be processed.")
                    .font(.subheadline)
                    .foregroundColor(.secondary)
            }
            .padding()
            .background(Color.orange.opacity(0.1))
            .cornerRadius(8)

            // Price summary
            VStack(spacing: 12) {
                HStack {
                    Text("Tour Price")
                    Spacer()
                    Text("$\(tour.price, specifier: "%.0f")")
                }

                Divider()

                HStack {
                    Text("Total")
                        .font(.title3)
                        .fontWeight(.bold)
                    Spacer()
                    Text("$\(tour.price, specifier: "%.0f")")
                        .font(.title3)
                        .fontWeight(.bold)
                }
            }
            .padding()
            .background(Color.gray.opacity(0.1))
            .cornerRadius(8)
        }
    }

    @ViewBuilder
    private func confirmationStep() -> some View {
        VStack(alignment: .leading, spacing: 16) {
            Text("Review & Confirm")
                .font(.title2)
                .fontWeight(.bold)

            if let booking = viewModel.booking {
                // Success state
                VStack(alignment: .leading, spacing: 12) {
                    HStack {
                        Image(systemName: "checkmark.circle.fill")
                            .foregroundColor(.green)
                            .font(.title2)
                        Text("Booking Confirmed!")
                            .font(.title3)
                            .fontWeight(.bold)
                            .foregroundColor(.green)
                    }

                    Text("Your booking has been successfully created.")
                        .foregroundColor(.secondary)
                }
                .padding()
                .background(Color.green.opacity(0.1))
                .cornerRadius(8)
            } else if viewModel.isLoading {
                HStack {
                    Spacer()
                    ProgressView("Creating booking...")
                    Spacer()
                }
            } else if let error = viewModel.error {
                VStack(alignment: .leading, spacing: 12) {
                    HStack {
                        Image(systemName: "exclamationmark.triangle.fill")
                            .foregroundColor(.red)
                        Text("Error")
                            .font(.subheadline)
                            .fontWeight(.medium)
                            .foregroundColor(.red)
                    }

                    Text(error)
                        .foregroundColor(.secondary)
                }
                .padding()
                .background(Color.red.opacity(0.1))
                .cornerRadius(8)
            } else {
                // Review state
                VStack(alignment: .leading, spacing: 12) {
                    Text("Tour: \(tour.title)")
                        .fontWeight(.medium)
                    Text("Location: \(tour.location)")
                    Text("Date: \(formatDate(selectedDate))")
                    if !notes.isEmpty {
                        Text("Notes: \(notes)")
                    }
                    Divider()
                    HStack {
                        Text("Total")
                            .font(.title3)
                            .fontWeight(.bold)
                        Spacer()
                        Text("$\(tour.price, specifier: "%.0f")")
                            .font(.title3)
                            .fontWeight(.bold)
                            .foregroundColor(.blue)
                    }
                }
                .padding()
                .background(Color.gray.opacity(0.1))
                .cornerRadius(8)
            }
        }
    }
}

struct StepView: View {
    let title: String
    let isCompleted: Bool
    let isActive: Bool

    var body: some View {
        VStack(spacing: 4) {
            ZStack {
                Circle()
                    .fill(isCompleted ? Color.blue : Color.gray.opacity(0.3))
                    .frame(width: 32, height: 32)

                if isCompleted {
                    Image(systemName: "checkmark")
                        .foregroundColor(.white)
                        .font(.system(size: 14, weight: .bold))
                }
            }

            Text(title)
                .font(.caption)
                .foregroundColor(isActive ? .blue : .secondary)
        }
    }
}

class BookingViewModel: ObservableObject {
    @Published var booking: Booking?
    @Published var isLoading = false
    @Published var error: String?

    private let apiClient = ApiClient(baseUrl: "http://localhost:8080")

    func createBooking(tourId: String, date: String, notes: String?, token: String) {
        isLoading = true
        error = nil

        DispatchQueue.global().async {
            do {
                let bookingResult = try self.apiClient.createBooking(tourId: tourId, date: date, notes: notes, token: token)
                DispatchQueue.main.async {
                    self.booking = bookingResult
                    self.isLoading = false
                }
            } catch {
                DispatchQueue.main.async {
                    self.error = "Failed to create booking: \(error.localizedDescription)"
                    self.isLoading = false
                }
            }
        }
    }
}

struct BookingView_Previews: PreviewProvider {
    static var previews: some View {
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

        BookingView(tour: mockTour)
    }
}
