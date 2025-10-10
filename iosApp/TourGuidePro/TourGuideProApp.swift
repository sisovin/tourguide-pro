//
//  TourGuideProApp.swift
//  TourGuidePro
//
//  Created by TourGuide Pro on 10/10/25.
//

import SwiftUI

@main
struct TourGuideProApp: App {
    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}

struct ContentView: View {
    var body: some View {
        VStack {
            Image(systemName: "globe")
                .imageScale(.large)
                .foregroundStyle(.tint)
            Text("Hello, TourGuide Pro!")
        }
        .padding()
    }
}

#Preview {
    ContentView()
}
