# Implementation Plan: TourGuide Pro Application

**Branch**: `001-i-am-building` | **Date**: 2025-10-10 | **Spec**: ../spec.md
**Input**: Feature specification from `/specs/001-i-am-building/spec.md`

**Note**: This template is filled in by the `/speckit.plan` command. See `.specify/templates/commands/plan.md` for the execution workflow.

## Summary

Build a comprehensive tour guide application with cross-platform mobile support (Android/iOS), modern web interface, and admin dashboard. Use KMM for shared business logic, Next.js/React for web frontend, Ktor for backend API, Prisma ORM with MongoDB for data management, and PHP for admin interface. Implement real-time location tracking, interactive maps, multimedia content, social sharing, and secure payment processing.

## Technical Context

**Language/Version**: Kotlin 1.9.0 (KMM), Java 17, JavaScript (Node.js 20+), PHP 8.4.5  
**Primary Dependencies**: Ktor 2.3.0, Prisma Client JS, MongoDB Node.js Driver, Next.js 15.5.2, React 19.2, Tailwind CSS v4, ShadCN UI, Stripe SDK, Mapbox GL JS  
**Storage**: MongoDB (with Prisma ORM)  
**Testing**: JUnit/Kotest for KMM, Jest for web, PHPUnit for PHP, Espresso/XCTest for mobile UI  
**Target Platform**: Android API 24+, iOS 14+, Web (Chrome 90+, Firefox 88+, Safari 14+)  
**Project Type**: Mobile + Web + Backend (cross-platform application)  
**Performance Goals**: 1000 concurrent users, <1 second search response time, <3 minutes booking completion, 10m location accuracy  
**Constraints**: Android API 24+ minimum, iOS via KMM compilation, modern web browsers, real-time GPS tracking, secure payment handling, GDPR compliance  
**Scale/Scope**: 1000+ concurrent users, 1000+ tours, 10000+ bookings, multimedia content storage

## Constitution Check

_GATE: Must pass before Phase 0 research. Re-check after Phase 1 design._

- Must utilize Kotlin Multiplatform Mobile (KMM) for shared business logic between Android and iOS platforms
- Must implement web interfaces using Next.js 15.5.2 with React 19.2 and App Router, styled with Tailwind CSS v4 and ShadCN UI components
- Must develop backend services using Ktor framework, integrated with Prisma ORM for type-safe database operations on MongoDB
- Must create admin dashboards using native PHP 8.4.5 CLI with JavaScript enhancements and Tailwind CSS v4 styling
- Must employ Prisma ORM with MongoDB for schema definition, migrations, and data operations
- Must follow TDD principles for all code development
- Must use Gradle for KMM builds, npm for web, composer for PHP
- Must include unit tests for shared code, integration tests for APIs, and UI tests for mobile/web
- Must adhere to specified technology stack versions and development environment (VS Code on Windows 11 with Android SDK)

## Project Structure

### Documentation (this feature)

```
specs/[###-feature]/
├── plan.md              # This file (/speckit.plan command output)
├── research.md          # Phase 0 output (/speckit.plan command)
├── data-model.md        # Phase 1 output (/speckit.plan command)
├── quickstart.md        # Phase 1 output (/speckit.plan command)
├── contracts/           # Phase 1 output (/speckit.plan command)
└── tasks.md             # Phase 2 output (/speckit.tasks command - NOT created by /speckit.plan)
```

### Source Code (repository root)

<!--
  ACTION REQUIRED: Replace the placeholder tree below with the concrete layout
  for this feature. Delete unused options and expand the chosen structure with
  real paths (e.g., apps/admin, packages/something). The delivered plan must
  not include Option labels.
-->

```
# [REMOVE IF UNUSED] Option 1: Single project (DEFAULT)
src/
├── models/
├── services/
├── cli/
└── lib/

tests/
├── contract/
├── integration/
└── unit/

# [REMOVE IF UNUSED] Option 2: Web application (when "frontend" + "backend" detected)
backend/
├── src/
│   ├── models/
│   ├── services/
│   └── api/
└── tests/

frontend/
├── src/
│   ├── components/
│   ├── pages/
│   └── services/
└── tests/

# [REMOVE IF UNUSED] Option 3: Mobile + API (when "iOS/Android" detected)
api/
└── [same as backend above]

ios/ or android/
└── [platform-specific structure: feature modules, UI flows, platform tests]
```

**Structure Decision**: [Document the selected structure and reference the real
directories captured above]

## Complexity Tracking

_Fill ONLY if Constitution Check has violations that must be justified_

| Violation                  | Why Needed         | Simpler Alternative Rejected Because |
| -------------------------- | ------------------ | ------------------------------------ |
| [e.g., 4th project]        | [current need]     | [why 3 projects insufficient]        |
| [e.g., Repository pattern] | [specific problem] | [why direct DB access insufficient]  |
