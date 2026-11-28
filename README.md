# HostelFix – Smart Hostel Complaint Management System
### CSE226 Capstone Project • Modern Android Application

[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.0-blue.svg?logo=kotlin)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-2024.06.00-green.svg?logo=android)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Material%203-M3-purple.svg)](https://m3.material.io)
[![Firebase](https://img.shields.io/badge/Firebase-Auth%20%7C%20Firestore%20%7C%20Storage%20%7C%20FCM-orange.svg?logo=firebase)](https://firebase.google.com)
[![Gemini AI](https://img.shields.io/badge/Google%20Gemini-1.5%20Flash-red.svg?logo=google)](https://aistudio.google.com)

---

## 📌 Project Overview

**HostelFix** is a centralized, AI-augmented Android application designed to modernize hostel maintenance management in university campuses. It replaces inefficient paper registers and manual complaint logging with real-time tracking, genuine Generative AI incident analysis, and role-based workflows for **Students**, **Hostel Wardens**, and **Central Administrators**.

---

## 🌟 Key Features

### 1. 🎓 Student Module
- **Institutional Authentication**: Pre-provisioned campus accounts; self-signup disabled to prevent external spam.
- **Incident Reporter**: Structured grievance submission with category, priority, room location, and detailed description.
- **AI Diagnostics & Triage**: Powered by Google Gemini 1.5 Flash to automatically detect urgency, suggest maintenance departments, and rewrite vague complaints into professional work orders.
- **1-Tap UI Replacement**: Single-tap actions ("Replace Sections", "Better Description", "Apply All") to auto-fill form metadata.
- **4-Stage Visual Timeline**: Real-time progress tracking from `Submitted` $\rightarrow$ `Assigned` $\rightarrow$ `In Progress` $\rightarrow$ `Resolved`.
- **5-Star Resolution Rating**: Submit quality reviews and ratings upon completion before ticket closure.

### 2. 🛡️ Warden Module
- **Hostel-Scoped Oversight**: Restricted monitoring of complaints strictly within the warden's assigned hostel (e.g. Boys Hostel BH5).
- **Urgent Emergency Alerts**: High-priority alert banner for rapid incident dispatch on critical water/electrical hazards.
- **Local Staff Allocation**: Direct technician assignment (Electrician, Plumber, Carpenter) and status updating.
- **Real-time Status Management**: Transition tickets to `In Progress` and `Resolved` with instant push to students.

### 3. 🏢 Admin Module
- **Campus Command Center**: Full view of all campus complaints and satisfaction metrics.
- **Multi-Parameter Filter**: Filter by Category, Urgency, Status, and Hostel building.
- **Department Dispatch**: Allocate specialized maintenance wings (*Electrical, Plumbing, IT, Housekeeping, Carpentry, Civil*).
- **Quality Metrics**: Aggregated 1–5 star student feedback tracking.
- **Automated Bulk Ingestion**: Onboard hundreds of residents and staff in seconds from CSV rosters via `scripts/import_users.py`.

### 4. 🔔 Targeted Real-Time Notifications
- **NotificationSyncManager**: Built on Cloud Firestore real-time snapshot listeners for zero-cost sub-second alerts.
- **Action-Directed Alerts**:
  - Student submits $\rightarrow$ Warden and Admin phones ring with heads-up alerts; student's phone stays silent.
  - Staff updates status $\rightarrow$ Student's phone immediately buzzes; staff phone stays silent.
- **Deep Linking**: Tapping notifications routes directly to the relevant complaint ticket.

---

## 🛠️ Technology Stack

- **Language**: Kotlin 2.0
- **UI Framework**: Jetpack Compose (BOM `2024.06.00`)
- **Design System**: Material 3 (Campus Blue-and-White theme)
- **Architecture**: MVVM + Clean Architecture (Unidirectional Data Flow)
- **Asynchronous & Streams**: Kotlin Coroutines & StateFlow
- **Backend**: Google Firebase (Authentication, Cloud Firestore, Firebase Storage, FCM)
- **AI Engine**: Google Generative AI Client SDK (`gemini-1.5-flash`)
- **Image Loading**: Coil Compose 2.6.0
- **Build System**: Gradle Version Catalogs (`libs.versions.toml`) with Kotlin DSL

---

## 🚀 Quick Start & Setup Instructions

### 1. Clone the Repository & Open in Android Studio
Open the project directory in **Android Studio Hedgehog / Iguana / Jellyfish** or newer (Java 17 JDK required).

### 2. Configure Firebase
1. Open the [Firebase Console](https://console.firebase.google.com/) and create a project named **HostelFix**.
2. Add an Android app with package name `com.cse226.hostelfix`.
3. Download `google-services.json` and place it in the `app/` folder:
   ```
   app/google-services.json
   ```
4. Enable **Email/Password** under Firebase Authentication.
5. Create a **Cloud Firestore** database and deploy [firestore.rules](file:///e:/Android%20Hostel%20fix/firestore.rules).
6. Enable **Firebase Storage** and deploy [storage.rules](file:///e:/Android%20Hostel%20fix/storage.rules).

### 3. Configure Google Gemini API Key
1. Obtain an API key from [Google AI Studio](https://aistudio.google.com/app/apikey).
2. Create `local.properties` in the project root:
   ```properties
   sdk.dir=C:\\Users\\<YourUsername>\\AppData\\Local\\Android\\Sdk
   GEMINI_API_KEY=AIzaSyYourGeneratedGeminiKeyHere
   ```
3. The build system injects this into `BuildConfig.GEMINI_API_KEY` at compile time without exposing keys in source control.

### 4. Build and Run
Select `app` and run on an Android 8.0+ (API 26+) physical device or emulator.

---

## 📁 Project Structure

```
com.cse226.hostelfix
├── HostelFixApp.kt                           # Application class & Notification Channels
├── MainActivity.kt                           # Single Activity hosting Jetpack Compose Navigation
│
├── data
│   ├── model                                 # DTOs: User, Complaint, AiAnalysisResult, Feedback, NotificationItem
│   ├── remote                                # GeminiAiService.kt, HostelFixMessagingService.kt
│   └── repository                            # Auth, Complaint, Admin, Warden, Notification Repositories
│
├── domain
│   ├── model                                 # Resource<T> (Success, Error, Loading)
│   ├── repository                            # Domain repository interfaces
│   └── usecase                               # AnalyzeComplaintWithGeminiUseCase.kt
│
├── navigation
│   ├── Screen.kt                             # Sealed routes
│   └── NavGraph.kt                           # Central role-based navigation graph
│
├── presentation
│   ├── theme                                 # Material 3 Color, Type, and Theme
│   ├── components                            # Reusable widgets (Cards, Badges, Timeline, Dialogs)
│   ├── auth                                  # LoginScreen, RegisterScreen, ForgotPasswordScreen
│   ├── student                               # StudentDashboardScreen, SubmitComplaintScreen, ComplaintTrackingScreen
│   ├── admin                                 # AdminDashboardScreen, AdminComplaintDetailScreen, AssignDialog
│   ├── warden                                # WardenDashboardScreen, WardenComplaintDetailScreen
│   ├── notification                          # NotificationScreen
│   └── profile                               # ProfileScreen & Dark Mode Toggle
│
└── utils                                     # Constants.kt, DateUtils.kt
```

---

## 📚 Capstone Documentation

- 📄 [Project Capstone Report](file:///e:/Android%20Hostel%20fix/PROJECT_REPORT.md): Comprehensive academic project report covering problem statement, architecture, schema, algorithms, and evaluation.
- 🧪 [Testing Documentation](file:///e:/Android%20Hostel%20fix/TESTING.md): Unit test suite and end-to-end verification test cases.
- 🚀 [Google Play Store Guide](file:///e:/Android%20Hostel%20fix/PLAY_STORE_GUIDE.md): Keystore signing, App Bundle (.aab) generation, and Play Console store listing instructions.
- 🔒 [Firestore Security Rules](file:///e:/Android%20Hostel%20fix/firestore.rules): Role-based database authorization rules.
- 📦 [Firebase Storage Rules](file:///e:/Android%20Hostel%20fix/storage.rules): Photo attachment validation rules.
