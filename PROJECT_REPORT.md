# CSE226 Capstone Project Report
# HostelFix – Smart Hostel Complaint Management System

**Course Code**: CSE226 (Mobile Application Development)  
**Project Title**: HostelFix – Smart Hostel Complaint Management System  
**Platform**: Android (Kotlin, Jetpack Compose, Material 3)  
**Backend & Cloud Services**: Google Firebase (Authentication, Cloud Firestore, Cloud Storage, FCM, Cloud Functions)  
**Background Sync**: Android Foreground Service (`dataSync`) & WorkManager (`2.9.0`)  
**Artificial Intelligence Engine**: Google Gemini API (`gemini-1.5-flash` / `gemini-2.0-flash` with semantic fallback)  

---

## Abstract

In university hostel environments, facility maintenance complaints—such as water leakage, electrical failures, furniture breakage, Wi-Fi outages, and sanitation concerns—are predominantly logged through manual paper registers or uncoordinated messaging channels. These traditional approaches suffer from poor visibility, delayed resolution, lack of accountability, and zero safety guidance for resident students during emergencies.

**HostelFix** is a smart, full-stack Android application designed to modernize and centralize hostel complaint management. Built using modern Android development practices (Kotlin, Jetpack Compose, Material 3, and Clean Architecture with MVVM), HostelFix provides dedicated role-based portals for **Students**, **Hostel Wardens**, and **Central Administrators**. The platform features AI triage using the **Google Gemini API**, real-time two-way complaint chat between students and staff, pull-to-refresh active dashboards paired with dedicated Resolved History screens, and reliable closed-app notifications.

---

## 1. Project Objectives

1. **Centralized Incident Logging**: Allow resident students to quickly submit facility complaints tagged with their exact hostel, block, and room numbers, supplemented by photo evidence.
2. **Automated AI Triage**: Utilize Google Gemini AI to analyze raw student complaints in natural language, automating priority detection, department routing, and immediate student safety tips.
3. **Transparent Resolution Tracking**: Provide students with an intuitive 5-step visual progression timeline from initial submission through review, assignment, active repair, and resolution.
4. **Role-Based Governance (RBAC)**: Enforce distinct dashboards and permissions for Students, Wardens (hostel/block-specific oversight), and Central Administrators (campus-wide dispatch and analytics).
5. **Accountability & Quality Assurance**: Enable 1–5 star student ratings and written feedback upon resolution, feeding into campus administrative satisfaction metrics.
6. **Real-Time Push Notifications**: Inform students instantly via Firebase Cloud Messaging whenever tickets are reviewed, assigned, or completed.

---

## 2. Technology Stack & Design Decisions

| Component | Selected Technology | Technical Justification |
| :--- | :--- | :--- |
| **Programming Language** | Kotlin 2.0 | First-class null safety, concise syntax, coroutines, and official Android support. |
| **UI Framework** | Jetpack Compose (BOM 2024.06.00) | Declarative UI toolkit enabling rapid component rendering, reactive state binding, and fluid animations. |
| **Design System** | Material 3 (Material You) | Institutional blue-and-white theme, accessible typography, rounded cards, and dynamic color. |
| **Architecture Pattern** | Clean Architecture + MVVM | Strict separation into `presentation`, `domain`, and `data` layers ensuring modularity, testability, and maintainability. |
| **Concurrency & Async** | Kotlin Coroutines & StateFlow | Non-blocking asynchronous I/O and reactive unidirectional data flow (UDF). |
| **Authentication** | Firebase Authentication | Secure email/password verification and identity management. |
| **Cloud Database** | Cloud Firestore | NoSQL document database providing real-time snapshot listeners for instant multi-user synchronization (with built-in SDK offline cache; no Room/SQLite DB required). |
| **Media Storage** | Firebase Storage | Scalable cloud bucket for incident photo attachments and user avatars. |
| **Notifications & Background Sync** | FCM + `HostelFixSyncService` + WorkManager (`2.9.0`) | Sticky `dataSync` foreground service + WorkManager periodic polling + FCM service (`HostelFixMessagingService`) and Cloud Function (`functions/index.js`) for reliable alerts even when the app is closed. |
| **Generative AI** | Google Gemini REST API + Semantic Fallback | Natural language facility triage, structured JSON extraction, and offline-resilient semantic fallback in `GeminiAiService`. |

---

## 3. System Architecture & Component Interaction

```
┌─────────────────────────────────────────────────────────────────┐
│                       Presentation Layer                        │
│   Jetpack Compose UI • Material 3 • Single Activity Architecture│
│                                                                 │
│   Auth Module           Student Module         Admin Module     │
│   - LoginScreen         - StudentDashboard     - AdminDashboard │
│   - RegisterScreen      - SubmitComplaint      - ComplaintDetail│
│   - ForgotPassword      - ComplaintTracking    - AssignDialog   │
│                         - ResolvedHistory      - ResolvedHistory│
│                                                                 │
│   Warden Module         Notification Module    Shared Widgets   │
│   - WardenDashboard     - NotificationScreen   - ComplaintCard  │
│   - WardenDetail        - ProfileScreen        - ChatCard       │
│   - ResolvedHistory                            - TimelineView   │
└────────────────────────────────▲────────────────────────────────┘
                                 │ Observes UiState (StateFlow)
                                 │ Emits Events / Intent Actions
┌────────────────────────────────┴────────────────────────────────┐
│                        ViewModel Layer                          │
│   AuthViewModel • StudentViewModel • AdminViewModel             │
│   WardenViewModel • NotificationViewModel • ProfileViewModel    │
└────────────────────────────────▲────────────────────────────────┘
                                 │ Executes Business Operations
┌────────────────────────────────┴────────────────────────────────┐
│                          Domain Layer                           │
│   Use Cases:                                                    │
│   - AnalyzeComplaintWithGeminiUseCase                           │
│   Domain Repository Contracts:                                  │
│   - AuthRepository • ComplaintRepository • AdminRepository      │
│   - WardenRepository • NotificationRepository • ChatRepository  │
└────────────────────────────────▲────────────────────────────────┘
                                 │ Implements Repository Contracts
┌────────────────────────────────┴────────────────────────────────┐
│                           Data Layer                            │
│   Data Transfer Objects (DTOs) & Repositories:                  │
│   - AuthRepositoryImpl • ComplaintRepositoryImpl                │
│   - AdminRepositoryImpl • WardenRepositoryImpl                  │
│   - NotificationRepositoryImpl • ChatRepositoryImpl             │
│   - GeminiAiService • StaffNotificationHelper                   │
│                                                                 │
│   Background & Remote Services:                                 │
│   Firebase Auth │ Cloud Firestore │ Firebase Storage │ FCM SDK  │
│   HostelFixSyncService │ NotificationPollWorker │ Cloud Funcs   │
└─────────────────────────────────────────────────────────────────┘
```

---

## 4. Firestore Database Schema Design

### 1. `users/{userId}` Collection
Represents verified user accounts with residency details and access credentials.
```json
{
  "userId": "firebase_auth_uid",
  "email": "student@university.edu",
  "fullName": "Aarav Sharma",
  "role": "STUDENT", // "STUDENT" | "ADMIN" | "WARDEN"
  "phoneNumber": "9876543210",
  "hostelName": "Bhaskara Hostel",
  "blockNumber": "Block B",
  "roomNumber": "204",
  "fcmToken": "fcm_device_registration_token",
  "createdAt": 1731772800000
}
```

### 2. `complaints/{complaintId}` Collection
Core incident entity tracking problem details, photo links, and assignment metadata.
```json
{
  "complaintId": "HF-20261116-4821",
  "studentId": "firebase_auth_uid",
  "studentName": "Aarav Sharma",
  "title": "Continuous water pipe leakage",
  "description": "My bathroom water pipe is leaking continuously and the entire floor is filled with water.",
  "category": "Plumbing",
  "priority": "High", // "Low" | "Medium" | "High"
  "department": "Plumbing Department",
  "hostel": "Bhaskara Hostel",
  "block": "Block B",
  "roomNumber": "204",
  "imageUrl": "https://firebasestorage.googleapis.com/.../attachment.jpg",
  "status": "In Progress", // "Submitted" | "Under Review" | "Assigned" | "In Progress" | "Resolved" | "Rejected"
  "assignedTo": "Ramesh Kumar (Plumber)",
  "aiSummary": "Continuous water leakage in bathroom.",
  "aiRecommendation": "Assign a maintenance worker immediately.",
  "rating": 5,
  "studentFeedback": "Plumber arrived within 30 minutes and replaced the faulty pipe fitting. Great work!",
  "createdAt": 1731772800000,
  "updatedAt": 1731774600000
}
```

### 2b. `complaints/{complaintId}/messages/{messageId}` Subcollection
Real-time two-way chat messages between the reporting student, hostel warden, and administrator.
```json
{
  "messageId": "uuid_v4",
  "complaintId": "HF-20261116-4821",
  "senderId": "firebase_auth_uid",
  "senderName": "Aarav Sharma",
  "senderRole": "STUDENT", // "STUDENT" | "WARDEN" | "ADMIN"
  "message": "Plumber can visit after 4 PM today.",
  "createdAt": 1731773100000
}
```

### 3. `feedback/{feedbackId}` Collection
Quality assurance ratings submitted by students upon ticket resolution.
```json
{
  "feedbackId": "uuid_v4",
  "complaintId": "HF-20261116-4821",
  "studentId": "firebase_auth_uid",
  "studentName": "Aarav Sharma",
  "rating": 5,
  "comments": "Fixed rapidly. Very satisfied.",
  "createdAt": 1731775000000
}
```

### 4. `notifications/{notificationId}` Collection
In-app and push notification records keyed by deterministic document IDs (`isRead` mapped explicitly via `@PropertyName("isRead")`).
```json
{
  "notificationId": "uuid_v4",
  "userId": "firebase_auth_uid",
  "complaintId": "HF-20261116-4821",
  "title": "Maintenance Staff Assigned",
  "message": "Your complaint has been assigned to Plumbing Department (Staff: Ramesh Kumar).",
  "type": "STAFF_ASSIGNED",
  "isRead": false,
  "createdAt": 1731773400000
}
```

### 5. `departments/{deptId}` Collection
Stores staff directory fallback mappings (`staff_directory` with `wardenBh5Uids` and `adminUids`) used when dispatching notifications to hostel wardens and campus administrators.

---

## 5. AI Complaint Analyzer Implementation

The AI integration uses Google's Gemini REST API (`generativelanguage.googleapis.com`) across candidate Flash models in [GeminiAiService.kt](file:///e:/Android%20Hostel%20fix/app/src/main/java/com/cse226/hostelfix/data/remote/GeminiAiService.kt), with a resilient local semantic triage fallback if cloud endpoints are unreachable.

### System Prompt Engineering
```text
You are the AI Complaint Analyzer for HostelFix, an intelligent campus hostel facility management system.
Analyze the following student complaint details:
Title: {title}
Description: {description}

Constraints:
- Category MUST strictly be one of: [Electricity, Plumbing, Water Supply, Wi-Fi and Internet, Cleaning, Furniture, Room Maintenance, Other]
- Priority MUST strictly be one of: [Low, Medium, High]
- Department MUST strictly be one of: [Electrical Department, Plumbing Department, Water & Sanitation, IT & Network Services, Housekeeping & Cleaning, Carpentry & Furniture, Civil & Room Maintenance, General Maintenance]

Provide output ONLY as a raw valid JSON object:
{
  "category": "String",
  "priority": "Low" | "Medium" | "High",
  "department": "String",
  "summary": "Short 1-sentence synopsis",
  "recommendation": "Recommended maintenance action",
  "troubleshootingSteps": ["Initial safety step 1", "Step 2"]
}
```

### Key AI Features Delivered:
1. **Natural Language AI + Resilient Fallback**: Primary triage runs via Gemini cloud models capable of understanding context and natural language, with an automatic semantic triage fallback if cloud endpoints are unreachable.
2. **Initial Safety Advice**: Warns students of potential hazards (e.g. *“Turn off room MCB breaker before touching switches”*, *“Shut off the angle stop valve”*).
3. **Interactive Review**: The student can inspect the AI's deductions, accept them with one tap, or manually override any field.

---

## 6. Functional Modules Breakdown

### 1. Authentication Module
- Student self-registration capturing campus residency details (Hostel, Block, Room No).
- Role-based tabs on Login (Student, Admin, Warden) with database role matching checks.
- Password recovery via Firebase Auth email dispatch.

### 2. Student Module
- **Active Dashboard & Pull-to-Refresh**: Real-time KPI summary (Total, Pending, In-Progress, Resolved) showing active unresolved complaints only, with swipe-down `PullToRefreshContainer` and clean top-bar navigation (History, Notifications, Profile; Logout centralized in Profile).
- **Resolved History Screen**: Dedicated `ResolvedHistoryScreen` accessible from the top bar, section header, or Resolved KPI card so resolved complaints move off the Home page automatically.
- **Incident Reporter**: Photo capture, unique ID generator (`HF-YYYYMMDD-XXXX`), and Gemini AI diagnostics preview.
- **Complaint Removal**: Reporting students can delete/remove their submitted complaints with confirmation from either the dashboard card or `ComplaintTrackingScreen`.
- **Progress Tracker & Two-Way Chat**: 5-step visual pipeline paired with `ComplaintChatCard` backed by `complaints/{complaintId}/messages`, delivering real-time notifications to Wardens and Admins.
- **Feedback Rating**: 1-to-5 star rating sheet for resolved complaints.

### 3. Admin Module
- **Campus Command Center**: Real-time overview of active campus complaints with swipe-down pull-to-refresh and a dedicated **Resolved History** screen (`AdminHistory`).
- **Urgent Issue Alert**: Red emergency banner highlighting high-priority unresolved incidents.
- **Multi-Filter Engine**: Filter dynamically by Category, Urgency, Status, and Hostel.
- **Department Dispatch & Chat**: Modal dialog to allocate specialized wings and technician names, plus `ComplaintChatCard` in `AdminComplaintDetailScreen` to reply directly to students.

### 4. Warden Module
- **Hostel-Scoped Oversight**: Restricted view of active complaints originating within the warden's assigned residence, with swipe-down pull-to-refresh and a **Resolved History** screen (`WardenHistory`).
- **Block Breakdown**: Quick filter chips across Block A, Block B, Block C, and Block D.
- **Local Dispatch & Chat**: Wardens can assign local maintenance staff, update resolution statuses, and message students directly from `WardenComplaintDetailScreen`.

### 5. Notification & Background Sync Module
- **Read-State Management**: Working per-item **"Mark as read"** and top-bar **"Mark All Read"** actions in `NotificationScreen`, keyed by Firestore document ID with explicit `@PropertyName("isRead")`.
- **Deep Linking**: Tapping notifications routes users directly to their role's complaint detail/tracking view.
- **Closed-App Alert Delivery**:
  - `HostelFixSyncService` (sticky `dataSync` foreground service) keeps `NotificationSyncManager` active even after closing the app.
  - `NotificationPollWorker` (WorkManager 15-minute periodic fallback) with `SharedPreferences` (`hostelfix_notified_prefs`) deduplication.
  - `HostelFixMessagingService` + `functions/index.js` (`sendPushOnNotificationCreated` Cloud Function) for instant FCM pushes when deployed.

### 6. Bulk User Onboarding Utility
- [scripts/import_users.py](file:///e:/Android%20Hostel%20fix/scripts/import_users.py) reads rosters from CSV (e.g., [scripts/users_template.csv](file:///e:/Android%20Hostel%20fix/scripts/users_template.csv)), creates/signs in Firebase Auth accounts, and writes corresponding `users/{uid}` Firestore documents automatically.

---

## 7. Security & Role-Based Access Control (RBAC)

Security is implemented in depth at both the presentation layer and the database layer:

1. **Presentation Routing**: Jetpack Compose `NavGraph` redirects users strictly to their permitted portal based on their authenticated `UserRole`.
2. **Firestore Security Rules ([firestore.rules](file:///e:/Android%20Hostel%20fix/firestore.rules))**:
   - Helper `userDocExists()` prevents null-evaluation errors when checking `ADMIN` or `WARDEN` roles.
   - Students can read/delete their own complaints (`studentId == request.auth.uid`), update complaints in `Submitted`/`Resolved` states, and read/create chat messages under `complaints/{complaintId}/messages` for their own tickets.
   - Modifying `assignedTo`, `department`, or advancing status across workflow stages is restricted to users with `ADMIN` or `WARDEN` roles.
   - Profile records under `users/{uid}` can only be created by the authenticated owner; notifications can only be read, acknowledged (`isRead`), and deleted by the recipient (`userId == request.auth.uid`).
3. **Storage Security Rules ([storage.rules](file:///e:/Android%20Hostel%20fix/storage.rules))**:
   - Uploads are strictly validated to ensure file size is under 5MB (complaint photos) or 3MB (profile photos) and `contentType` conforms to valid image formats (`image/*`).
4. **Secret Key Safety**: `local.properties` (`GEMINI_API_KEY`) and `app/google-services.json` are excluded from version control via [.gitignore](file:///e:/Android%20Hostel%20fix/.gitignore); Gemini keys are injected at compile time via `BuildConfig.GEMINI_API_KEY`, and only `.example` templates are tracked in Git.

---

## 8. Conclusion

**HostelFix** successfully satisfies all requirements of the CSE226 capstone project. By replacing error-prone manual complaint systems with a reactive, AI-augmented, and transparent mobile platform, HostelFix establishes high standards of institutional maintenance management, rapid incident resolution, and resident safety.
