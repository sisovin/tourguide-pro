//
//  CreateTourView.swift
//  TourGuidePro
//
//  Created by TourGuide Pro on 10/11/25.
//

import SwiftUI
import PhotosUI

struct CreateTourView: View {
    @StateObject private var viewModel = CreateTourViewModel()
    @State private var showingImagePicker = false
    @State private var selectedImages: [PhotosPickerItem] = []

    let onTourCreated: () -> Void

    var body: some View {
        NavigationView {
            ScrollView {
                VStack(spacing: 24) {
                    // Tour Information Section
                    VStack(alignment: .leading, spacing: 16) {
                        Text("Tour Information")
                            .font(.headline)

                        VStack(spacing: 16) {
                            TextField("Tour Title", text: $viewModel.title)
                                .textFieldStyle(RoundedBorderTextFieldStyle())
                                .padding(.horizontal)

                            TextField("Location", text: $viewModel.location)
                                .textFieldStyle(RoundedBorderTextFieldStyle())
                                .padding(.horizontal)

                            HStack {
                                TextField("Price ($)", text: $viewModel.priceText)
                                    .textFieldStyle(RoundedBorderTextFieldStyle())
                                    .keyboardType(.decimalPad)

                                TextField("Duration (hours)", text: $viewModel.durationText)
                                    .textFieldStyle(RoundedBorderTextFieldStyle())
                                    .keyboardType(.numberPad)
                            }
                            .padding(.horizontal)

                            TextField("Max Participants", text: $viewModel.maxParticipantsText)
                                .textFieldStyle(RoundedBorderTextFieldStyle())
                                .keyboardType(.numberPad)
                                .padding(.horizontal)
                        }
                    }
                    .padding()
                    .background(Color.white)
                    .cornerRadius(12)
                    .shadow(color: Color.black.opacity(0.05), radius: 4, x: 0, y: 2)

                    // Description Section
                    VStack(alignment: .leading, spacing: 16) {
                        Text("Description")
                            .font(.headline)

                        TextEditor(text: $viewModel.description)
                            .frame(minHeight: 100)
                            .padding(8)
                            .background(Color.gray.opacity(0.1))
                            .cornerRadius(8)
                    }
                    .padding()
                    .background(Color.white)
                    .cornerRadius(12)
                    .shadow(color: Color.black.opacity(0.05), radius: 4, x: 0, y: 2)

                    // Multimedia Section
                    VStack(alignment: .leading, spacing: 16) {
                        Text("Photos & Videos")
                            .font(.headline)

                        if viewModel.selectedImages.isEmpty {
                            VStack(spacing: 16) {
                                Image(systemName: "photo.on.rectangle")
                                    .font(.system(size: 48))
                                    .foregroundColor(.gray)

                                Text("Add photos and videos to showcase your tour")
                                    .foregroundColor(.gray)
                                    .multilineTextAlignment(.center)

                                PhotosPicker(
                                    selection: $selectedImages,
                                    maxSelectionCount: 10,
                                    matching: .images
                                ) {
                                    Text("Select Images")
                                        .fontWeight(.semibold)
                                        .foregroundColor(.white)
                                        .padding(.horizontal, 24)
                                        .padding(.vertical, 12)
                                        .background(Color.blue)
                                        .cornerRadius(8)
                                }
                            }
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 32)
                        } else {
                            // Image Grid
                            LazyVGrid(columns: Array(repeating: GridItem(.flexible()), count: 3), spacing: 8) {
                                ForEach(viewModel.selectedImages.indices, id: \.self) { index in
                                    ZStack(alignment: .topTrailing) {
                                        if let uiImage = viewModel.selectedImages[index] {
                                            Image(uiImage: uiImage)
                                                .resizable()
                                                .scaledToFill()
                                                .frame(width: 100, height: 100)
                                                .cornerRadius(8)
                                                .clipped()
                                        } else {
                                            Rectangle()
                                                .fill(Color.gray.opacity(0.3))
                                                .frame(width: 100, height: 100)
                                                .cornerRadius(8)
                                        }

                                        Button(action: {
                                            viewModel.removeImage(at: index)
                                        }) {
                                            Image(systemName: "xmark.circle.fill")
                                                .foregroundColor(.red)
                                                .background(Color.white)
                                                .clipShape(Circle())
                                        }
                                        .offset(x: 8, y: -8)
                                    }
                                }

                                // Add more button
                                if viewModel.selectedImages.count < 10 {
                                    PhotosPicker(
                                        selection: $selectedImages,
                                        maxSelectionCount: 10 - viewModel.selectedImages.count,
                                        matching: .images
                                    ) {
                                        ZStack {
                                            Rectangle()
                                                .fill(Color.gray.opacity(0.2))
                                                .frame(width: 100, height: 100)
                                                .cornerRadius(8)

                                            Image(systemName: "plus")
                                                .font(.title2)
                                                .foregroundColor(.gray)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    .padding()
                    .background(Color.white)
                    .cornerRadius(12)
                    .shadow(color: Color.black.opacity(0.05), radius: 4, x: 0, y: 2)

                    Spacer(minLength: 32)
                }
                .padding()
            }
            .navigationTitle("Create Tour")
            .navigationBarItems(
                leading: Button("Cancel") {
                    // Dismiss sheet
                    onTourCreated() // This will close the sheet
                },
                trailing: Button("Create") {
                    viewModel.createTour()
                }
                .disabled(viewModel.isLoading || !viewModel.isValid)
            )
            .overlay {
                if viewModel.isLoading {
                    Color.black.opacity(0.3)
                        .edgesIgnoringSafeArea(.all)
                    ProgressView("Creating tour...")
                        .padding()
                        .background(Color.white)
                        .cornerRadius(12)
                        .shadow(radius: 8)
                }
            }
            .alert(item: $viewModel.errorMessage) { error in
                Alert(
                    title: Text("Error"),
                    message: Text(error.message),
                    dismissButton: .default(Text("OK"))
                )
            }
            .onChange(of: selectedImages) { newItems in
                viewModel.loadImages(from: newItems)
            }
            .onChange(of: viewModel.tourCreated) { created in
                if created {
                    onTourCreated()
                }
            }
        }
    }
}

struct CreateTourView_Previews: PreviewProvider {
    static var previews: some View {
        CreateTourView(onTourCreated: {})
    }
}
