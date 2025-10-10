# TourGuide Pro

A comprehensive cross-platform mobile and web application for tour guidance services built with Kotlin Multiplatform Mobile (KMM).

## Features

- **Cross-platform mobile apps** for Android and iOS using KMM
- **Modern web interface** built with Next.js 15.5.2 and React 19.2
- **Real-time location tracking** and interactive maps
- **Multimedia content support** with cloud storage
- **Social sharing capabilities**
- **Admin dashboard** for platform management
- **Secure payment processing** with Stripe

## Technology Stack

- **Frontend**: Next.js 15.5.2 + React 19.2 + Tailwind CSS v4 + ShadCN UI
- **Mobile**: Kotlin Multiplatform Mobile (KMM)
- **Backend**: Ktor Framework
- **Database**: MongoDB with Prisma ORM
- **Admin**: PHP 8.4.5 CLI
- **Maps**: Mapbox
- **Payments**: Stripe
- **Storage**: AWS S3
- **Notifications**: Firebase

## Project Structure

```
tourguide-pro/
├── frontend/          # Next.js web application
├── backend/           # Ktor backend API
├── shared/            # KMM shared module
├── androidApp/        # Android-specific code
├── iosApp/            # iOS-specific code
├── phpWeb/            # PHP admin dashboard
├── database/          # Prisma schemas and migrations
├── specs/             # Feature specifications and planning
└── docs/              # Documentation
```

## Getting Started

See `specs/001-i-am-building/quickstart.md` for detailed setup instructions.

## Development

This project follows TDD principles with comprehensive testing across all platforms.

## Contributing

1. Follow the constitution guidelines in `.specify/memory/constitution.md`
2. Use the speckit workflow for feature development
3. Ensure all tests pass before committing

## License

[Add license information]
