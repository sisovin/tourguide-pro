<!--
Sync Impact Report:
- Version change: (initial) → 1.0.0
- List of modified principles: All principles added (Cross-Platform Mobile Development, Modern Web Technologies, Robust Backend Architecture, Admin Dashboard Excellence, Data Integrity and Performance)
- Added sections: Technology Stack and Environment, Development Workflow
- Removed sections: None
- Templates requiring updates: plan-template.md (constitution check updated), spec-template.md (constitution compliance section added), tasks-template.md (constitution reference added)
- Follow-up TODOs: None
-->

# TourGuide Pro - Android Mobile + iOS Mobile Application Constitution

## Core Principles

### Cross-Platform Mobile Development

Utilize Kotlin Multiplatform Mobile (KMM) for shared business logic between Android and iOS platforms, ensuring code reusability, consistency, and reduced development time. Shared modules must be independently testable and follow platform-specific best practices.

### Modern Web Technologies

Implement web interfaces using Next.js 15.5.2 with React 19.2 and App Router, styled with Tailwind CSS v4 and ShadCN UI components. Ensure responsive design, accessibility, and performance optimization for web applications.

### Robust Backend Architecture

Develop backend services using Ktor framework, integrated with Prisma ORM for type-safe database operations on MongoDB. APIs must be RESTful, secure, and scalable, with proper error handling and logging.

### Admin Dashboard Excellence

Create advanced admin dashboards using native PHP 8.4.5 CLI with JavaScript enhancements and Tailwind CSS v4 styling. Dashboards must provide comprehensive management capabilities with intuitive UI and real-time data updates.

### Data Integrity and Performance

Employ Prisma ORM with MongoDB for schema definition, migrations, and data operations. Ensure data consistency, efficient querying, and scalability. All database interactions must be type-safe and optimized.

## Technology Stack and Environment

Development must use VS Code on Windows 11 with Android SDK installed. Target platforms include Android (API 24+), iOS (via KMM), Web (modern browsers). All components must adhere to specified versions: Next.js 15.5.2, React 19.2, PHP 8.4.5, Ktor latest stable, Prisma latest, MongoDB latest.

## Development Workflow

Follow TDD principles for all code. Use Gradle for KMM builds, npm for web, composer for PHP. Testing includes unit tests for shared code, integration tests for APIs, and UI tests for mobile/web. Deployment requires automated builds and environment-specific configurations.

## Governance

Constitution supersedes all practices. Amendments require consensus and documentation. All code must comply with principles; violations require justification. Use project-document.md for runtime guidance.

**Version**: 1.0.0 | **Ratified**: 2025-10-10 | **Last Amended**: 2025-10-10
