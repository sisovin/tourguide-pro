# Quick Start Guide: TourGuide Pro Application

**Date**: 2025-10-10
**Version**: 1.0.0

## Prerequisites

### System Requirements

- **OS**: Windows 11 (development), Android/iOS (target platforms)
- **RAM**: 8GB minimum, 16GB recommended
- **Storage**: 20GB free space
- **Network**: Stable internet connection

### Development Tools

- **VS Code**: Latest version with Android SDK extension
- **Java**: JDK 17 (for Android/KMM)
- **Node.js**: v20+ (for Next.js and Prisma)
- **Kotlin**: 1.9.0+ (included with KMM)
- **PHP**: 8.4.5 CLI (for admin dashboard)
- **Android SDK**: API 24+ with emulator
- **MongoDB**: Local installation or cloud instance

### Accounts & API Keys

- **Stripe**: For payment processing
- **Mapbox**: For maps and location services
- **AWS**: For S3 storage and CloudFront
- **SendGrid**: For email notifications
- **Firebase**: For push notifications

## Installation

### 1. Clone Repository

```bash
git clone <repository-url>
cd tourguide-pro
git checkout 001-i-am-building
```

### 2. Backend Setup (Ktor)

```bash
cd backend
# Configure environment variables
cp .env.example .env
# Edit .env with your MongoDB URL, JWT secret, etc.

# Build and run
./gradlew build
./gradlew run
```

### 3. Database Setup (Prisma + MongoDB)

```bash
cd database
npm install
# Configure MongoDB connection in schema.prisma
npx prisma generate
npx prisma db push
```

### 4. Frontend Setup (Next.js)

```bash
cd frontend
npm install
# Configure environment variables
cp .env.local.example .env.local
# Add Mapbox token, API URLs, etc.

npm run dev
```

### 5. Mobile Setup (KMM)

```bash
# Android
cd androidApp
./gradlew build
./gradlew installDebug

# iOS (requires macOS)
cd iosApp
# Open in Xcode and build
```

### 6. Admin Dashboard Setup (PHP)

```bash
cd phpWeb
composer install
npm install
# Configure database connection
cp config.example.php config.php

php -S localhost:8000 -t public
```

## Configuration

### Environment Variables

Create `.env` files in each module:

**Backend (.env)**:

```
DATABASE_URL=mongodb://localhost:27017/tourguide
JWT_SECRET=your-secret-key
STRIPE_SECRET_KEY=sk_test_...
MAPBOX_ACCESS_TOKEN=pk.ey...
AWS_ACCESS_KEY_ID=...
AWS_SECRET_ACCESS_KEY=...
AWS_S3_BUCKET=...
SENDGRID_API_KEY=...
```

**Frontend (.env.local)**:

```
NEXT_PUBLIC_API_URL=http://localhost:8080/api
NEXT_PUBLIC_MAPBOX_TOKEN=pk.ey...
NEXT_PUBLIC_STRIPE_PUBLISHABLE_KEY=pk_test_...
```

**Database (schema.prisma)**:

```
datasource db {
  provider = "mongodb"
  url      = env("DATABASE_URL")
}
```

## Running the Application

### Development Mode

```bash
# Terminal 1: Backend
cd backend && ./gradlew run

# Terminal 2: Database migrations
cd database && npx prisma studio

# Terminal 3: Frontend
cd frontend && npm run dev

# Terminal 4: Admin dashboard
cd phpWeb && php -S localhost:8000 -t public
```

### Mobile Development

```bash
# Android
cd androidApp && ./gradlew installDebug
# Open Android Studio and run emulator

# iOS (on macOS)
cd iosApp && open TourGuidePro.xcodeproj
# Build and run in Xcode
```

## Testing

### Backend Tests

```bash
cd backend
./gradlew test
```

### Frontend Tests

```bash
cd frontend
npm test
```

### Mobile Tests

```bash
# Android
cd androidApp
./gradlew test

# iOS
cd iosApp
xcodebuild test -scheme TourGuidePro
```

## API Documentation

Access API docs at `http://localhost:8080/docs` (if Swagger enabled) or view `specs/001-i-am-building/contracts/api-contracts.yaml`

## Troubleshooting

### Common Issues

1. **MongoDB Connection Error**

   - Ensure MongoDB is running locally or cloud URL is correct
   - Check network connectivity

2. **Android Build Failures**

   - Verify Android SDK installation
   - Check JAVA_HOME environment variable

3. **iOS Build Issues**

   - Requires macOS with Xcode
   - Install CocoaPods dependencies

4. **Prisma Errors**
   - Run `npx prisma generate` after schema changes
   - Ensure MongoDB is accessible

### Logs

- **Backend**: Check console output or logs/ directory
- **Frontend**: Browser developer tools console
- **Mobile**: Android Studio/XCode debug console

## Next Steps

1. Complete user registration and authentication flow
2. Implement tour creation and management
3. Add booking system with Stripe integration
4. Integrate Mapbox for maps and location services
5. Add multimedia upload to AWS S3
6. Implement real-time location tracking
7. Add push notifications via Firebase
8. Deploy to staging environment

For detailed implementation, see the task breakdown in `tasks.md`.
