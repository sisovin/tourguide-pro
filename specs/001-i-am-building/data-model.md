# Data Model: TourGuide Pro Application

**Date**: 2025-10-10
**Feature**: TourGuide Pro Application

## Overview

The data model is designed for MongoDB with Prisma ORM, providing type-safe database operations. All entities include standard timestamp fields for auditing.

## User Entity

**Purpose**: Represents application users (tourists, guides, admins)

**Fields**:

- `id`: String (ObjectId, primary key)
- `email`: String (unique, required, email format validation)
- `passwordHash`: String (required, bcrypt hashed)
- `name`: String (required, 2-100 characters)
- `role`: Enum (TOURIST, GUIDE, ADMIN) - default TOURIST
- `createdAt`: DateTime (auto-generated)
- `updatedAt`: DateTime (auto-updated)

**Relationships**:

- One-to-many: User → Tours (if role = GUIDE)
- One-to-many: User → Bookings

**Validation Rules**:

- Email must be unique and valid format
- Name must be 2-100 characters, alphanumeric + spaces
- Password must be 8+ characters with complexity requirements

**Indexes**:

- Unique index on email
- Index on role for filtering

## Tour Entity

**Purpose**: Represents available tours created by guides

**Fields**:

- `id`: String (ObjectId, primary key)
- `title`: String (required, 5-200 characters)
- `description`: String (required, 20-2000 characters)
- `location`: String (required, address/location name)
- `latitude`: Float (required, -90 to 90)
- `longitude`: Float (required, -180 to 180)
- `price`: Float (required, positive, max 10000)
- `duration`: Int (required, minutes, 30-480)
- `guideId`: String (foreign key to User, required)
- `multimedia`: String[] (array of S3 URLs, max 10 items)
- `isActive`: Boolean (default true)
- `createdAt`: DateTime (auto-generated)
- `updatedAt`: DateTime (auto-updated)

**Relationships**:

- Many-to-one: Tour → User (guide)
- One-to-many: Tour → Bookings

**Validation Rules**:

- Title and description have length limits
- Geographic coordinates must be valid
- Price must be positive and reasonable
- Duration must be reasonable for a tour
- Multimedia URLs must be valid S3 URLs

**Indexes**:

- Index on guideId
- Index on location for search
- Index on isActive
- Geospatial index on [latitude, longitude]

## Booking Entity

**Purpose**: Represents tour reservations by users

**Fields**:

- `id`: String (ObjectId, primary key)
- `userId`: String (foreign key to User, required)
- `tourId`: String (foreign key to Tour, required)
- `date`: DateTime (required, future date)
- `status`: Enum (PENDING, CONFIRMED, COMPLETED, CANCELLED) - default PENDING
- `paymentId`: String (Stripe payment intent ID)
- `notes`: String (optional, max 500 characters)
- `createdAt`: DateTime (auto-generated)
- `updatedAt`: DateTime (auto-updated)

**Relationships**:

- Many-to-one: Booking → User
- Many-to-one: Booking → Tour
- One-to-many: Booking → Locations

**Validation Rules**:

- Booking date must be in the future
- Cannot book own tour (userId != tour.guideId)
- Payment required for CONFIRMED status

**State Transitions**:

- PENDING → CONFIRMED (payment successful)
- CONFIRMED → COMPLETED (tour finished)
- PENDING/CONFIRMED → CANCELLED (user or guide cancellation)

**Indexes**:

- Compound index on [userId, status]
- Index on tourId
- Index on date
- Index on status

## Location Entity

**Purpose**: Tracks GPS coordinates during active tours

**Fields**:

- `id`: String (ObjectId, primary key)
- `bookingId`: String (foreign key to Booking, required)
- `latitude`: Float (required, -90 to 90)
- `longitude`: Float (required, -180 to 180)
- `timestamp`: DateTime (required, indexed)
- `accuracy`: Float (required, meters, 0-100)
- `speed`: Float (optional, m/s)
- `altitude`: Float (optional, meters)

**Relationships**:

- Many-to-one: Location → Booking

**Validation Rules**:

- Coordinates must be valid geographic positions
- Accuracy must be reasonable (0-100 meters)
- Timestamp must be within booking time range

**Indexes**:

- Index on bookingId
- Compound index on [bookingId, timestamp]
- Geospatial index on [latitude, longitude]

## Database Schema (Prisma)

```prisma
model User {
  id            String   @id @default(auto()) @map("_id") @db.ObjectId
  email         String   @unique
  passwordHash  String
  name          String
  role          UserRole @default(TOURIST)
  tours         Tour[]
  bookings      Booking[]
  createdAt     DateTime @default(now())
  updatedAt     DateTime @updatedAt

  @@map("users")
}

model Tour {
  id          String     @id @default(auto()) @map("_id") @db.ObjectId
  title       String
  description String
  location    String
  latitude    Float
  longitude   Float
  price       Float
  duration    Int
  guideId     String     @db.ObjectId
  guide       User       @relation(fields: [guideId], references: [id])
  multimedia  String[]
  isActive    Boolean    @default(true)
  bookings    Booking[]
  createdAt   DateTime   @default(now())
  updatedAt   DateTime   @updatedAt

  @@map("tours")
}

model Booking {
  id         String         @id @default(auto()) @map("_id") @db.ObjectId
  userId     String         @db.ObjectId
  user       User           @relation(fields: [userId], references: [id])
  tourId     String         @db.ObjectId
  tour       Tour           @relation(fields: [tourId], references: [id])
  date       DateTime
  status     BookingStatus  @default(PENDING)
  paymentId  String?
  notes      String?
  locations  Location[]
  createdAt  DateTime       @default(now())
  updatedAt  DateTime       @updatedAt

  @@map("bookings")
}

model Location {
  id         String   @id @default(auto()) @map("_id") @db.ObjectId
  bookingId  String   @db.ObjectId
  booking    Booking  @relation(fields: [bookingId], references: [id])
  latitude   Float
  longitude  Float
  timestamp  DateTime
  accuracy   Float
  speed      Float?
  altitude   Float?

  @@map("locations")
}

enum UserRole {
  TOURIST
  GUIDE
  ADMIN
}

enum BookingStatus {
  PENDING
  CONFIRMED
  COMPLETED
  CANCELLED
}
```
