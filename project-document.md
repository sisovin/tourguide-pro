# TourGuide Pro - Comprehensive Project Document
## Android + iOS Mobile Application with Modern Web Stack

---

## 1. Project Overview

### 1.1 Project Description
TourGuide Pro is a cross-platform mobile and web application built using Kotlin Multiplatform Mobile (KMM) that provides comprehensive tour guidance services. The application features real-time location tracking, interactive maps, multimedia content, and social sharing capabilities.

### 1.2 Technology Stack
- **Frontend**: Next.js 15.5.2 + React 19.2 + App Router
- **Mobile**: Kotlin Multiplatform Mobile (KMM)
- **Styling**: Tailwind CSS v4 + ShadCN UI Components
- **Backend**: Ktor Framework
- **Database**: MongoDB with Prisma ORM
- **Web Admin**: Native PHP 8.4.5 CLI + JavaScript
- **Development**: VS Code on Windows 11
- **Target Platforms**: Android, iOS, Web

---

## 2. System Architecture

### 2.1 High-Level Architecture
```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Mobile Apps   │    │   Web Frontend  │    │   PHP Web Admin │
│  (Android/iOS)  │    │   (Next.js)     │    │   (PHP 8.4.5)   │
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                       │                       │
         └───────────────────────────────────────────────┘
                                │
                        ┌─────────────────┐
                        │   KMM Shared    │
                        │    Module       │
                        └─────────────────┘
                                │
                        ┌─────────────────┐
                        │  Ktor Backend   │
                        └─────────────────┘
                                │
                        ┌─────────────────┐
                        │  Prisma ORM     │
                        └─────────────────┘
                                │
                        ┌─────────────────┐
                        │   MongoDB       │
                        └─────────────────┘
```

### 2.2 Directory Structure
```
tourguide-pro/
├── frontend/                 # Next.js 15.5.2 + React 19.2
│   ├── app/                 # App Router
│   ├── components/          # React components
│   ├── lib/                 # Utilities & configurations
│   └── styles/              # Tailwind CSS v4
├── phpWeb/                  # PHP Admin Dashboard
│   ├── src/
│   ├── public/
│   └── templates/
├── backend/                 # Ktor Backend
│   ├── src/
│   ├── resources/
│   └── build.gradle.kts
├── shared/                  # KMM Shared Module
│   ├── src/
│   │   ├── commonMain/
│   │   ├── androidMain/
│   │   └── iosMain/
│   └── build.gradle.kts
├── androidApp/              # Android-specific code
│   ├── src/
│   └── build.gradle.kts
├── iosApp/                  # iOS-specific code
│   ├── TourGuidePro/
│   └── TourGuidePro.xcodeproj
├── database/                # Prisma schemas & migrations
│   ├── schema.prisma
│   └── migrations/
└── docs/                    # Documentation
```

---

## 3. Development Environment Setup

### 3.1 Prerequisites Installation

#### Windows 11 Development Environment
```powershell
# Install Chocolatey package manager
Set-ExecutionPolicy Bypass -Scope Process -Force
[System.Net.ServicePointManager]::SecurityProtocol = [System.Net.ServicePointManager]::SecurityProtocol -bor 3072
iex ((New-Object System.Net.WebClient).DownloadString('https://community.chocolatey.org/install.ps1'))

# Install required packages
choco install -y openjdk17 nodejs-lts python php kotlin gradle
```

#### Android Development Setup
```powershell
# Install Android SDK
choco install -y android-sdk

# Set environment variables
[Environment]::SetEnvironmentVariable("ANDROID_HOME", "$env:LOCALAPPDATA\Android\Sdk", "User")
[Environment]::SetEnvironmentVariable("PATH", "$env:PATH;$env:ANDROID_HOME\platform-tools", "User")
```

#### iOS Development Requirements
- macOS machine for iOS compilation (required for KMM iOS targets)
- Xcode 14.0 or later
- CocoaPods

### 3.2 VS Code Extensions
```json
{
  "recommendations": [
    "kotlin.lang",
    "bradlc.vscode-tailwindcss",
    "ms-vscode.vscode-json",
    "esbenp.prettier-vscode",
    "ms-vscode.cpptools",
    "redhat.java",
    "ms-vscode.makefile-tools",
    "prisma.prisma"
  ]
}
```

---

## 4. Frontend Implementation (Next.js 15.5.2)

### 4.1 Project Setup
```bash
# Create Next.js project
npx create-next-app@latest frontend --typescript --tailwind --eslint --app
cd frontend

# Install dependencies
npm install react@19.2.0 react-dom@19.2.0
npm install tailwindcss@latest @tailwindcss/vite@latest
npm install class-variance-authority clsx tailwind-merge
npm install lucide-react
```

### 4.2 Tailwind CSS v4 Configuration
```javascript
// tailwind.config.js
import { type Config } from 'tailwindcss'

export default {
  content: [
    './pages/**/*.{js,ts,jsx,tsx,mdx}',
    './components/**/*.{js,ts,jsx,tsx,mdx}',
    './app/**/*.{js,ts,jsx,tsx,mdx}',
  ],
  theme: {
    extend: {
      colors: {
        border: 'hsl(var(--border))',
        background: 'hsl(var(--background))',
        foreground: 'hsl(var(--foreground))',
      },
    },
  },
  plugins: [],
} satisfies Config
```

### 4.3 ShadCN UI Components Integration
```bash
# Initialize ShadCN UI
npx shadcn-ui@latest init

# Add components
npx shadcn-ui@latest add button
npx shadcn-ui@latest add card
npx shadcn-ui@latest add input
npx shadcn-ui@latest add dialog
```

---

## 5. PHP Web Admin Implementation

### 5.1 Project Structure
```
phpWeb/
├── src/
│   ├── Controllers/
│   ├── Models/
│   ├── Services/
│   └── Views/
├── public/
│   ├── css/
│   ├── js/
│   └── index.php
├── templates/
│   ├── base.html.php
│   └── components/
├── composer.json
└── package.json
```

### 5.2 PHP 8.4.5 CLI Setup
```json
{
  "name": "tourguide-pro/phpweb",
  "type": "project",
  "require": {
    "php": "^8.4.5",
    "ext-json": "*",
    "ext-curl": "*"
  },
  "autoload": {
    "psr-4": {
      "TourGuidePro\\": "src/"
    }
  }
}
```

### 5.3 Tailwind CSS v4 Integration
```bash
# Install Tailwind CSS v4
npm install -D tailwindcss@latest @tailwindcss/vite@latest
npx tailwindcss init -p
```

---

## 6. Backend Implementation (Ktor)

### 6.1 Ktor Project Setup
```kotlin
// backend/build.gradle.kts
plugins {
    kotlin("jvm") version "1.9.0"
    application
    kotlin("plugin.serialization") version "1.9.0"
}

dependencies {
    implementation("io.ktor:ktor-server-core:2.3.0")
    implementation("io.ktor:ktor-server-netty:2.3.0")
    implementation("io.ktor:ktor-serialization-kotlinx-json:2.3.0")
    implementation("io.ktor:ktor-server-content-negotiation:2.3.0")
    implementation("io.ktor:ktor-server-cors:2.3.0")
    implementation("org.litote.kmongo:kmongo:4.10.0")
    implementation("ch.qos.logback:logback-classic:1.4.7")
}
```

### 6.2 Ktor Application Configuration
```kotlin
// backend/src/main/kotlin/Application.kt
fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0") {
        install(ContentNegotiation) {
            json()
        }
        install(CORS) {
            anyHost()
        }
        configureRouting()
        configureDatabase()
    }.start(wait = true)
}
```

---

## 7. Kotlin Multiplatform Mobile (KMM) Setup

### 7.1 Shared Module Configuration
```kotlin
// shared/build.gradle.kts
plugins {
    kotlin("multiplatform")
    id("com.android.library")
}

kotlin {
    androidTarget {
        compilations.all {
            kotlinOptions {
                jvmTarget = "17"
            }
        }
    }
    
    iosX64()
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
                implementation("io.ktor:ktor-client-core:2.3.0")
                implementation("io.ktor:ktor-client-content-negotiation:2.3.0")
                implementation("io.ktor:ktor-serialization-kotlinx-json:2.3.0")
            }
        }
        
        val androidMain by getting {
            dependencies {
                implementation("io.ktor:ktor-client-android:2.3.0")
            }
        }
        
        val iosMain by getting {
            dependencies {
                implementation("io.ktor:ktor-client-darwin:2.3.0")
            }
        }
    }
}
```

### 7.2 Shared Business Logic
```kotlin
// shared/src/commonMain/kotlin/com/tourguidepro/shared/TourManager.kt
expect class Platform() {
    val platform: String
}

class TourManager {
    suspend fun getTours(): List<Tour> {
        return apiClient.getTours()
    }
    
    suspend fun getTourDetails(tourId: String): TourDetails {
        return apiClient.getTourDetails(tourId)
    }
}
```

---

## 8. Database Schema with Prisma ORM

### 8.1 Prisma Schema Definition
```prisma
// database/schema.prisma
generator client {
  provider = "prisma-client-js"
}

datasource db {
  provider = "mongodb"
  url      = env("DATABASE_URL")
}

model User {
  id        String   @id @default(auto()) @map("_id") @db.ObjectId
  email     String   @unique
  name      String
  role      UserRole
  createdAt DateTime @default(now())
  updatedAt DateTime @updatedAt
  
  tours     Tour[]
  
  @@map("users")
}

model Tour {
  id          String   @id @default(auto()) @map("_id") @db.ObjectId
  title       String
  description String
  location    String
  price       Float
  duration    Int
  guideId     String   @db.ObjectId
  createdAt   DateTime @default(now())
  updatedAt   DateTime @updatedAt
  
  guide       User     @relation(fields: [guideId], references: [id])
  bookings    Booking[]
  
  @@map("tours")
}

model Booking {
  id        String   @id @default(auto()) @map("_id") @db.ObjectId
  userId    String   @db.ObjectId
  tourId    String   @db.ObjectId
  date      DateTime
  status    BookingStatus
  createdAt DateTime @default(now())
  
  user      User     @relation(fields: [userId], references: [id])
  tour      Tour     @relation(fields: [tourId], references: [id])
  
  @@map("bookings")
}

enum UserRole {
  ADMIN
  GUIDE
  TOURIST
}

enum BookingStatus {
  PENDING
  CONFIRMED
  CANCELLED
  COMPLETED
}
```

### 8.2 Prisma Client Setup
```bash
# Initialize Prisma
npx prisma generate
npx prisma db push
```

---

## 9. Mobile Platform Implementation

### 9.1 Android App Configuration
```kotlin
// androidApp/build.gradle.kts
plugins {
    id("com.android.application")
    kotlin("android")
}

android {
    namespace = "com.tourguidepro.android"
    compileSdk = 34
    
    defaultConfig {
        applicationId = "com.tourguidepro.android"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }
    
    buildFeatures {
        compose = true
    }
    
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.3"
    }
}

dependencies {
    implementation(project(":shared"))
    implementation("androidx.compose.ui:ui:1.5.4")
    implementation("androidx.compose.ui:ui-tooling:1.5.4")
    implementation("androidx.compose.foundation:foundation:1.5.4")
    implementation("androidx.activity:activity-compose:1.8.0")
}
```

### 9.2 iOS App Configuration
```swift
// iosApp/TourGuidePro/TourGuideProApp.swift
import SwiftUI
import shared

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
        ComposeView()
            .ignoresSafeArea(.all)
    }
}

struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        return Main_iosKt.MainViewController()
    }
    
    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}
```

---

## 10. Development Workflow

### 10.1 Build Process
```bash
# Build entire project
./gradlew build

# Build specific modules
./gradlew :shared:build
./gradlew :androidApp:assembleDebug
./gradlew :backend:build

# Run Prisma migrations
npx prisma migrate dev --name init

# Start development servers
npm run dev                    # Next.js frontend
./gradlew :backend:run         # Ktor backend
php -S localhost:8000 -t phpWeb/public  # PHP admin
```

### 10.2 Testing Strategy
```kotlin
// shared/src/commonTest/kotlin/TourManagerTest.kt
class TourManagerTest {
    
    @Test
    fun testTourLoading() = runTest {
        val tourManager = TourManager()
        val tours = tourManager.getTours()
        assertTrue(tours.isNotEmpty())
    }
}
```

---

## 11. Deployment Configuration

### 11.1 Environment Variables
```bash
# .env file
DATABASE_URL="mongodb://localhost:27017/tourguidepro"
KTOR_ENVIRONMENT=development
NEXT_PUBLIC_API_URL="http://localhost:8080"
ANDROID_SDK_ROOT="C:\Users\${username}\AppData\Local\Android\Sdk"
```

### 11.2 Production Build Scripts
```powershell
# build.ps1 - Windows build script
Write-Host "Building TourGuide Pro..." -ForegroundColor Green

# Build shared module
./gradlew :shared:build

# Build Android APK
./gradlew :androidApp:assembleRelease

# Build backend JAR
./gradlew :backend:shadowJar

Write-Host "Build completed successfully!" -ForegroundColor Green
```

---

## 12. Project Timeline & Milestones

### Phase 1: Foundation (Weeks 1-4)
- Environment setup and configuration
- Basic project structure creation
- Database schema design and implementation
- Shared KMM module setup

### Phase 2: Core Features (Weeks 5-8)
- Backend API development
- Mobile UI implementation
- Web frontend development
- Basic tour management features

### Phase 3: Advanced Features (Weeks 9-12)
- Location services integration
- Payment processing
- Social features
- Admin dashboard completion

### Phase 4: Polish & Launch (Weeks 13-16)
- Testing and bug fixes
- Performance optimization
- App store submission
- Production deployment

---

## 13. Maintenance & Monitoring

### 13.1 Logging Strategy
```kotlin
// Backend logging configuration
import org.slf4j.LoggerFactory

val logger = LoggerFactory.getLogger("TourGuidePro")

fun logError(message: String, exception: Exception) {
    logger.error(message, exception)
}
```

### 13.2 Performance Monitoring
- Application performance monitoring (APM)
- Database query optimization
- Mobile app performance profiling
- Web vitals monitoring for Next.js frontend

---

