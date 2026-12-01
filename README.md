# LinKap

> **Offline-First Community Health Record Management & Monitoring System for Barangay Health Workers**

[![Android SDK](https://img.shields.io/badge/API-24%2B%20(Android%207.0%2B)-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Room DB](https://img.shields.io/badge/Database-Room%202.8.5-4285F4?style=for-the-badge&logo=sqlite&logoColor=white)](https://developer.android.com/training/data-storage/room)
[![Firebase](https://img.shields.io/badge/Backend-Firebase%20BOM%2034.19.0-FFCA28?style=for-the-badge&logo=firebase&logoColor=black)](https://firebase.google.com/)

---

## Table of Contents
- [Project Overview](#project-overview)
- [Key Features](#key-features)
- [Application Screenshots](#application-screenshots)
- [User Roles](#user-roles)
- [System Architecture](#system-architecture)
- [Technology Stack](#technology-stack)
- [Offline-First Functionality](#offline-first-functionality)
- [Database & Data Synchronization](#database--data-synchronization)
- [Security & Access Control](#security--access-control)
- [Hardware & Permissions](#hardware--permissions)
- [Installation & Setup](#installation--setup)
- [Project Structure](#project-structure)
- [Testing](#testing)
- [Known Limitations](#known-limitations)
- [Future Enhancements](#future-enhancements)
- [Contributors](#contributors)
- [Academic Information](#academic-information)
- [License](#license)

---

## Project Overview

**LinKap** is an offline-first Android mobile application engineered specifically for **Barangay Health Workers (BHWs)** and **Municipal/Barangay Health Staff**. Designed for community health management in the Philippines, LinKap streamlines household registration, resident profiling, field visit tracking, and follow-up activities.

### The Problem
In many rural and semi-urban barangays, BHWs rely on paper-based forms to record household visits and health statistics. This manual workflow presents severe challenges:
- High risk of data loss, damage, or entry errors.
- Lack of real-time visibility for supervising health staff.
- Internet connectivity dead zones during field visits in remote puroks.
- Delayed reporting and difficulty tracking overdue medical follow-ups.

### The Solution
LinKap bridges field operations and administrative monitoring through an **offline-first paradigm**. BHWs can perform all essential field tasks without an active internet connection. Data is stored locally in an embedded SQLite/Room database and automatically synchronized with Google Cloud Firestore when connectivity becomes available. Supervising Staff gain access to centralized dashboards, coverage statistics, visit logs, and interactive household coverage maps.

---

## Key Features

The application is structured around four primary operational modules:

### 1. Household and Resident Management
- **Household Registration & Profiling**: Capture household codes, purok locations, street details, and barangay assignments.
- **Resident Records**: Register individual residents with full demographic information (full name, birthdate, sex, relationship to household head, contact details, active status).
- **Resident Management**: Edit and update resident profiles as household structures evolve.
- **Search & Filter**: Search households and residents by name, household code, or purok.
- **QR Code Integration**:
  - **Scanning**: Uses **CameraX** and **ML Kit Barcode Scanning** to instantly scan QR codes on household physical tags or registration cards.
  - **Generation**: Uses **ZXing** to generate unique QR codes for household identification.

### 2. Offline Field Visit Recording & GPS Tracking
- **Targeted Visit Logging**: Select specific households and residents present during a field visit.
- **Visit Categorization**: Categorize visits (e.g., Routine Check, Immunization, Maternal Care, Senior Care, Follow-up).
- **Detailed Notes**: Add qualitative field notes and observations per visit.
- **GPS Coordinate Capture**: Captures exact latitude, longitude, and accuracy metadata using `FusedLocationProviderClient`.
- **Offline Persistence**: All field visit logs are saved immediately to local Room storage, guaranteeing zero data loss in remote areas.

### 3. Cloud Synchronization & Visit Monitoring
- **Background Synchronization**: Powered by **Android WorkManager** (`SyncWorker`) running background sync jobs when network constraints (`CONNECTED`) are met.
- **2-Way Cloud Firestore Sync**: Bidirectional sync between Room and Cloud Firestore for Households, Residents, Visits, and Follow-ups.
- **Robust Conflict & Duplicate Handling**: Document IDs preserve uniqueness across local and cloud environments; updates use atomic merge operations.
- **Automated Retry Logic**: Failed sync operations are automatically queued and retried with exponential backoff policies.
- **Sync Status Indicators**: Real-time cards display network state (`ONLINE` / `OFFLINE`), pending local changes, and timestamp of the last successful sync.
- **Visit History Logs**: Detailed history view allowing BHWs and Staff to inspect past visits, included residents, and GPS tags.

### 4. Follow-up Management & Staff Monitoring
- **Follow-up Management**: Create, view, update, and resolve follow-up tasks linked to specific households.
- **Status Categorization**: Real-time filtering by `PENDING`, `OVERDUE`, and `COMPLETED` follow-ups.
- **Staff Administrative Dashboard**: Supervising Staff receive high-level metrics on total households, registered residents, completed visits, active BHWs, and pending follow-ups.
- **BHW Monitoring**: Monitor individual BHW synchronization activity and activate or deactivate BHW user accounts.
- **Interactive Household Coverage Map**: Powered by **OpenStreetMap (Osmdroid)** with Google Maps fallback options, visualizing visited vs. unvisited households, spatial coverage percentages, and unmapped entries lacking GPS coordinates.

---

## Application Screenshots

> [!NOTE]
> The screenshots below represent key user interfaces for both BHW and Staff roles.

### BHW Interface
| Login Screen | BHW Dashboard | Household Management | Field Visit Recording |
| :---: | :---: | :---: | :---: |
| ![Login Screen](docs/screenshots/bhw_login.png) | ![BHW Dashboard](docs/screenshots/bhw_home.png) | ![Household Management](docs/screenshots/bhw_households.png) | ![Field Visit Screen](docs/screenshots/bhw_visit.png) |

| QR Code Scanner | Follow-up Tasks | Profile & Sync Status |
| :---: | :---: | :---: |
| ![QR Scanner](docs/screenshots/bhw_qr.png) | ![Follow-up Tasks](docs/screenshots/bhw_followups.png) | ![Profile Screen](docs/screenshots/bhw_profile.png) |

### Staff Interface
| Staff Overview Dashboard | Visit Monitoring Log | BHW Account Management | Household Coverage Map |
| :---: | :---: | :---: | :---: |
| ![Staff Dashboard](docs/screenshots/staff_dashboard.png) | ![Visit Monitoring](docs/screenshots/staff_visits.png) | ![BHW Management](docs/screenshots/staff_bhw.png) | ![Coverage Map](docs/screenshots/staff_map.png) |

---

## User Roles

LinKap enforces role-based user authorization with strict data isolation at the barangay level:

```
                  ┌─────────────────────────────────────────┐
                  │              LinKap App                 │
                  └────────────────────┬────────────────────┘
                                       │
                    ┌──────────────────┴──────────────────┐
                    ▼                                     ▼
      ┌───────────────────────────┐         ┌───────────────────────────┐
      │   Barangay Health Worker  │         │  Municipal / Staff User   │
      │           (BHW)           │         │          (STAFF)          │
      └─────────────┬─────────────┘         └─────────────┬─────────────┘
                    │                                     │
      ├─ Household & Resident Entry         ├─ Barangay Overview Dashboard
      ├─ Field Visit Logging & GPS          ├─ Household & Resident Inspection
      ├─ QR Code Scanning & Generation      ├─ Field Visit & Follow-up Logs
      ├─ Follow-up Creation & Updates       ├─ Household Coverage Map (OSM)
      └─ Offline Room Data Sync             └─ BHW Status Toggle (Active/Inactive)
```

| User Role | Permissions & Responsibilities | Access Boundaries |
| :--- | :--- | :--- |
| **BHW (Barangay Health Worker)** | Full field access: Register households, add/edit residents, record visits with GPS coordinates, scan household QR codes, create follow-up reminders, and sync data offline. | Scoped strictly to the BHW's assigned `barangayId`. |
| **STAFF (Health Staff / Admin)** | Supervisory access: Access administrative dashboards, monitor field visits and follow-ups across the barangay, inspect coverage maps, and toggle BHW account active/inactive statuses. | Scoped to the Staff's assigned `barangayId`. |

> [!IMPORTANT]
> **Account Provisioning Note**: BHW and Staff accounts are authorized and provisioned by system administrators in Firebase Console / Cloud Firestore. Staff-managed account creation within the mobile app is not currently implemented.

---

## System Architecture

LinKap follows modern Android architectural principles using **MVVM (Model-View-ViewModel)**, **Clean Architecture**, and the **Repository Pattern**.

```mermaid
graph TD
    subgraph UI Layer [UI Layer - Jetpack Compose]
        A[Composable Screens] --> B[ViewModels / StateFlow]
    end

    subgraph Domain & Data Layer [Data & Repository Layer]
        B --> C[Repositories]
        C --> D[UserSessionManager]
        C --> E[Room Local Database]
        C --> F[FirestoreSyncEngine]
    end

    subgraph Local Storage [Local Persistence]
        E --> G[(Room SQLite DB)]
        G --> H[Households Table]
        G --> I[Residents Table]
        G --> J[Visits Table]
        G --> K[FollowUps Table]
    end

    subgraph Background Sync [Background WorkManager]
        L[SyncWorker] --> F
        M[ConnectivityObserver] --> L
    end

    subgraph Cloud Layer [Firebase Backend Services]
        F <--> N[(Cloud Firestore)]
        C <--> O[Firebase Auth]
    end
```

### Key Components
1. **Jetpack Compose UI**: Declarative UI layer featuring Material 3 design elements, custom top/bottom navigation bars, dynamic status badges, and custom themes.
2. **ViewModels**: Retain UI state via Kotlin `StateFlow` and handle business logic off the main thread using Coroutines.
3. **Repositories**: Act as the single source of truth (`HouseholdRepository`, `ResidentRepository`, `VisitRepository`, `FollowUpRepository`, `AuthRepository`, `BhwManagementRepository`), encapsulating data access from local DAOs and remote sources.
4. **AppModule**: Provides manual Dependency Injection (DI) as a lightweight singleton object initializing the database, session manager, and repositories.
5. **UserSessionManager**: Manages active user sessions (`uid`, `barangayId`, `role`) using encrypted SharedPreferences.

---

## Technology Stack

The technology stack and verified library versions utilized in LinKap include:

| Component | Library / Framework | Version | Purpose |
| :--- | :--- | :--- | :--- |
| **Language** | Kotlin | `2.2.10` | Primary development language |
| **Target / Compile SDK** | Android SDK | `37` (Min SDK `24`) | Target platform level (Android 7.0+) |
| **Build System** | AGP (Android Gradle Plugin) | `9.5.1` | Build pipeline management |
| **UI Toolkit** | Jetpack Compose (BOM) | `2026.02.01` | Declarative UI framework |
| **Design System** | Material 3 | `1.5.0` | Modern UI styling & components |
| **Local Database** | Room | `2.8.5` | Local SQLite object mapping |
| **Background Sync** | WorkManager | `2.11.1` | Deferred offline sync scheduling |
| **Backend & Auth** | Firebase BOM | `34.19.0` | Cloud Firestore & Firebase Authentication |
| **Camera & Vision** | CameraX | `1.5.2` | Camera preview lifecycle management |
| **Barcode Scanning** | ML Kit Barcode | `17.3.0` | On-device QR code scanning |
| **QR Code Generation**| ZXing Core | `3.5.3` | Matrix QR code generation |
| **Location Services** | Play Services Location | `21.4.0` | GPS coordinate retrieval |
| **Interactive Maps** | OpenStreetMap (Osmdroid)| `6.1.18` | Offline & online household coverage mapping |
| **Map Utilities** | Google Maps Compose | `4.4.1` | Map rendering fallback layers |

---

## Offline-First Functionality

LinKap guarantees uninterrupted productivity in low-connectivity environment through an offline-first data lifecycle:

```mermaid
sequenceDiagram
    autonumber
    actor BHW as Barangay Health Worker
    participant UI as Jetpack Compose UI
    participant Repo as Repository
    participant Room as Local Room DB
    participant Work as WorkManager (SyncWorker)
    participant Engine as FirestoreSyncEngine
    participant Cloud as Cloud Firestore

    BHW->>UI: Record Field Visit / Resident
    UI->>Repo: Save Record
    Repo->>Room: Insert Record (syncStatus = 'PENDING')
    Room-->>UI: Instantly UI Updated via StateFlow

    alt Internet Unavailable
        Note over Room,Work: Device remains offline. Data safe in Room DB.
    else Internet Restored
        Work->>Engine: Trigger SyncWorker (Network CONNECTED)
        Engine->>Room: Query Pending Records
        Engine->>Cloud: Upload Households -> Residents -> Visits -> FollowUps
        Cloud-->>Engine: Upload Confirmation (Success)
        Engine->>Room: Update syncStatus = 'SYNCED', lastSyncedAt = Timestamp
        Engine->>Cloud: Download Remote Changes for Barangay
        Engine->>Room: Merge Remote Records into Local DB
        Room-->>UI: UI Refreshed with Sync Confirmation
    end
```

### How Offline Sync Works
1. **Local Writes**: When a BHW creates or modifies a record, it is written immediately to Room with a `syncStatus` flag of `"PENDING"`.
2. **Immediate Feedback**: The UI updates instantly via Kotlin `StateFlow` observers emitting directly from the Room DAO.
3. **Connectivity Monitoring**: `ConnectivityObserver` monitors network availability using Android's `ConnectivityManager`.
4. **Triggered Synchronization**: When an active internet connection is detected, `SyncManager` enqueues a `SyncWorker` task with network constraints (`NetworkType.CONNECTED`).
5. **Dependency-Ordered Engine**: `FirestoreSyncEngine` executes sync in topological order to satisfy foreign key relationships:
   - **Upload Order**: Households $\rightarrow$ Residents $\rightarrow$ Visits $\rightarrow$ Follow-ups.
   - **Download Order**: Households $\rightarrow$ Residents $\rightarrow$ Visits $\rightarrow$ Follow-ups.
6. **Error Resilience & Retry**: If a network request fails midway, affected entities remain marked as `"FAILED"` or `"PENDING"` and are safely retried during the next sync cycle.

---

## Database & Data Synchronization

### Local Room Database Schema
The SQLite database (`AppDatabase` v5) consists of six primary entities:

| Entity / Table | Description | Primary Key | Key Fields |
| :--- | :--- | :--- | :--- |
| `households` | Household records | `householdId` (UUID) | `householdCode`, `purok`, `street`, `barangay`, `latitude`, `longitude`, `barangayId`, `syncStatus`, `isArchived` |
| `residents` | Resident profile data | `residentId` (UUID) | `householdId` (FK), `firstName`, `lastName`, `birthDate`, `sex`, `relationshipToHead`, `contactNumber`, `barangayId`, `syncStatus` |
| `visits` | Field visit entries | `visitId` (UUID) | `householdId` (FK), `visitDate`, `visitCategory`, `notes`, `latitude`, `longitude`, `barangayId`, `syncStatus` |
| `visit_residents` | Junction table (Visit-Resident) | `(visitId, residentId)` | Foreign keys referencing `visits` and `residents` with cascade delete |
| `follow_ups` | Medical follow-up tasks | `followUpId` (UUID) | `householdId` (FK), `title`, `description`, `dueDate`, `status` (`PENDING`/`COMPLETED`), `barangayId`, `syncStatus` |
| `connection_logs` | Local connectivity events | `logId` (Auto-inc) | `eventType`, `message`, `timestamp`, `syncStatus` |

### Barangay-Level Data Isolation
To prevent cross-tenant data leakage between different barangays:
- Every entity contains a `barangayId` column.
- All Room DAO queries filter explicitly by `WHERE barangayId = :barangayId`.
- `FirestoreSyncEngine` queries Firestore collections (`/households`, `/residents`, `/visits`, `/follow_ups`) strictly filtered by the authenticated user's assigned `barangayId`.

---

## Security & Access Control

1. **Authentication**: Users authenticate using Firebase Email/Password Authentication.
2. **User Profile Verification**: Upon sign-in, `AuthRepository` fetches `/users/{uid}` from Cloud Firestore to enforce mandatory checks:
   - Account exists in authorized user roster.
   - User role is either `"BHW"` or `"STAFF"`.
   - Account is active (`isActive == true`).
   - Profile has a valid `barangayId` assigned.
3. **Session Security**: Session tokens and credentials are saved locally in `UserSessionManager`.
4. **Offline Auth Support**: For genuine network drops, offline session validation allows cached BHW credentials to access local records without re-authenticating over the network.
5. **Firestore Security Rules**: Remote collections restrict access based on request authentication (`request.auth != null`) and matching `barangayId` attributes.
6. **Data Storage Notice**: Local data is stored securely in the app's private internal storage directory (`/data/data/com.group13.linkap/databases/`).

---

## Hardware & Permissions

LinKap requests specific Android runtime permissions to support field operations:

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
<uses-permission android:name="android.permission.CAMERA" />
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
```

| Permission | Feature Purpose | Graceful Fallback on Denial |
| :--- | :--- | :--- |
| **`CAMERA`** | Scanning household QR codes using CameraX & ML Kit. | Displays warning prompt; allows manual code entry or selection. |
| **`ACCESS_FINE_LOCATION`** & **`ACCESS_COARSE_LOCATION`** | Capturing GPS coordinates during visit logs & coverage mapping. | Allows visit entry without GPS tags; flags entry as "Unmapped" on coverage map. |
| **`INTERNET`** & **`ACCESS_NETWORK_STATE`** | Monitoring network state and executing cloud sync. | App operates seamlessly in offline mode, buffering changes locally. |

---

## Installation & Setup

### Prerequisites
- **Android Studio**: Ladybug (2024.2.1) or newer recommended.
- **JDK**: Java Development Kit 11 or 17.
- **Android SDK**: API Level 37 (Minimum supported: API 24 / Android 7.0).
- **Firebase Account**: Firebase project with Auth and Firestore enabled.

### Step-by-Step Setup Guide

1. **Clone the Repository**
   ```bash
   git clone https://github.com/YourOrganization/LinKap.git
   cd LinKap
   ```

2. **Open in Android Studio**
   - Launch Android Studio.
   - Select **Open** and choose the cloned `LinKap` root directory.

3. **Firebase Configuration**
   - Go to the [Firebase Console](https://console.firebase.google.com/).
   - Create a new project named **LinKap**.
   - Add an Android Application with package name: `com.group13.linkap`.
   - Download the `google-services.json` file.
   - Move `google-services.json` into the `app/` directory of the project (`LinKap/app/google-services.json`).

4. **Configure Firebase Authentication & Firestore**
   - In Firebase Console, enable **Email/Password** under **Authentication** $\rightarrow$ **Sign-in method**.
   - Create a Cloud Firestore database in Production mode.
   - Create a `/users` collection and add initial user documents:
     ```json
     // /users/{uid}
     {
       "fullName": "Jane Doe",
       "email": "bhw.janedoe@example.com",
       "role": "BHW",
       "barangayId": "alangilan",
       "isActive": true
     }
     ```

5. **Gradle Sync & Build**
   - In Android Studio, click **Sync Project with Gradle Files**.
   - Build the project by selecting **Build** $\rightarrow$ **Make Project** or running:
     ```bash
     ./gradlew assembleDebug
     ```

6. **Run the Application**
   - Connect an Android physical device or start an Android Virtual Device (AVD).
   - Click **Run 'app'** (`Shift + F10`).

---

## Project Structure

```
LinKap/
├── app/
│   ├── build.gradle.kts                # App module build configuration
│   └── src/
│       ├── androidTest/                # Compose UI Instrumentation Tests
│       ├── test/                       # Unit tests (Coverage Map & SQLite)
│       └── main/
│           ├── AndroidManifest.xml     # Application manifest & permissions
│           ├── assets/leaflet/          # Leaflet map JS/CSS assets
│           └── java/com/group13/linkap/
│               ├── LinKapApp.kt        # Application class
│               ├── MainActivity.kt      # Main Entry Point Activity & NavHost
│               ├── data/
│               │   ├── local/          # Room DB, DAOs, Entities, UserSessionManager
│               │   │   ├── AppDatabase.kt
│               │   │   ├── UserSessionManager.kt
│               │   │   ├── dao/        # HouseholdDao, ResidentDao, VisitDao, etc.
│               │   │   └── entity/     # Room Entity Data Classes
│               │   ├── model/          # UserProfile & Domain Data Models
│               │   ├── repository/     # Data Repositories
│               │   └── scanner/        # QrCodeAnalyzer (ML Kit CameraX)
│               ├── di/
│               │   └── AppModule.kt    # Dependency Injection Singleton Provider
│               ├── sync/
│               │   ├── ConnectivityObserver.kt
│               │   ├── FirestoreSyncEngine.kt
│               │   ├── SyncManager.kt
│               │   └── SyncWorker.kt   # WorkManager CoroutineWorker
│               ├── ui/
│               │   ├── components/     # Custom Composables (Bars, Cards)
│               │   ├── screens/        # UI Screen Composables & ViewModels
│               │   │   ├── auth/       # Login Screen & ViewModel
│               │   │   ├── followups/  # Follow-up Management Screens
│               │   │   ├── home/       # BHW Home Screen
│               │   │   ├── households/ # Household & Resident Registration
│               │   │   ├── map/        # Household Coverage Map
│               │   │   ├── profile/    # Profile & Account Screen
│               │   │   ├── scanner/    # CameraX QR Scanner Screen
│               │   │   ├── staff/      # Staff Dashboard & Monitoring
│               │   │   └── visits/     # Field Visit Recording & Details
│               │   └── theme/          # Material 3 Color, Type, Shape & Theme
│               └── util/               # LocationHelper & QrCodeGenerator
└── gradle/
    └── libs.versions.toml              # Central Version Catalog
```

---

## Testing

LinKap includes automated test suites covering unit logic and UI interactions:

- **Unit Tests (`app/src/test/`)**:
  - `CoverageMapViewModelTest.kt`: Validates GPS coordinate derivation logic under various household visit scenarios (unvisited, visited with GPS, and fallback to historical GPS coordinates).
  - `ExampleUnitTest.kt`: Validates local SQLite Room schema integrity and table structure.
- **Instrumentation Tests (`app/src/androidTest/`)**:
  - `ExampleInstrumentedTest.kt`: Conducts end-to-end Compose UI tests using `createComposeRule`, simulating Staff user interactions, tab navigation, and visit card clicks.

### Executing Tests
To execute all local unit tests via Gradle:
```bash
./gradlew test
```
To run connected instrumentation tests on a device or emulator:
```bash
./gradlew connectedAndroidTest
```

---

## Known Limitations

1. **Barangay Scope Boundary**: Users are tied to a single assigned `barangayId`. Multi-barangay aggregation across municipal boundaries requires separate administrative accounts.
2. **Staff Account Management**: Staff can toggle account activation status (`isActive`), but creating new BHW accounts must currently be performed via Firebase Console or administrative tools.
3. **Database Encryption**: The embedded Room SQLite database is stored in standard application internal storage; SQLCipher encryption at rest is not currently enabled.
4. **Cloud Backend Requirement**: Cloud synchronization relies on Google Firebase (Auth & Firestore).

---

## Future Enhancements

- [ ] **In-App BHW Account Creation**: Enable authorized Staff users to invite and provision new BHW accounts directly within the app.
- [ ] **SQLCipher Database Encryption**: Implement local database encryption at rest using SQLCipher for Room.
- [ ] **Advanced Reporting & PDF Export**: Generate exportable PDF/Excel monthly health reports for municipal health offices.
- [ ] **SMS Fallback Alerts**: Send automated SMS reminders to residents for upcoming medical follow-ups.
- [ ] **Enhanced Offline Analytics**: Compute localized barangay health trend insights directly on-device.

---

## Contributors

Developed with dedication by **Group 13**:

| Name | Role | Responsibilities |
| :--- | :--- | :--- |
| **Group 13 Member 1** | Lead Android Engineer | System architecture, Jetpack Compose UI, Room DB & WorkManager Sync Engine |
| **Group 13 Member 2** | Backend & Security Specialist | Firebase Authentication, Cloud Firestore integration, & Security Rules |
| **Group 13 Member 3** | Quality Assurance & UI/UX | Map integration (OpenStreetMap), CameraX ML Kit QR integration, & Testing |

---

## Academic Information

- **Institution**: Batangas State University – The National Engineering University
- **Campus**: Alangilan Campus
- **College**: College of Informatics and Computing Sciences (CICS)
- **Course**: Capstone Project / Course Design
- **Project Name**: LinKap - Offline-First Community Health Record Management & Monitoring System

---

## License

*License not yet specified.* All rights reserved by the development team and Batangas State University - Alangilan Campus. Unauthorized copying, distribution, or modification of this software is strictly prohibited without explicit written consent.
