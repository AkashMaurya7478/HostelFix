# CSE226 Capstone Project Report
# HostelFix – Smart Hostel Complaint Management System

**Course Code**: CSE226 (Mobile Application Development)  
**Project Title**: HostelFix – Smart Hostel Complaint Management System  
**Platform**: Android (Kotlin, Jetpack Compose, Material 3)  
**Backend & Cloud Services**: Google Firebase (Authentication, Cloud Firestore, Cloud Storage, FCM)  
**Artificial Intelligence Engine**: Google Gemini API (`gemini-1.5-flash`)  

---

## Abstract

In university hostel environments, facility maintenance complaints—such as water leakage, electrical failures, furniture breakage, Wi-Fi outages, and sanitation concerns—are predominantly logged through manual paper registers or uncoordinated messaging channels. These traditional approaches suffer from poor visibility, delayed resolution, lack of accountability, and zero safety guidance for resident students during emergencies.

**HostelFix** is a smart, full-stack Android application designed to modernize and centralize hostel complaint management. Built using modern Android development practices (Kotlin, Jetpack Compose, Material 3, and Clean Architecture with MVVM), HostelFix provides dedicated role-based portals for **Students**, **Hostel Wardens**, and **Central Administrators**. Crucially, the platform features a genuine AI integration using the **Google Gemini Generative AI SDK (`gemini-1.5-flash`)**, which automatically inspects incident descriptions to identify categories, estimate urgency, recommend maintenance wings, generate summaries, and provide immediate safety and troubleshooting instructions to students.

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
| **Cloud Database** | Cloud Firestore | NoSQL document database providing real-time snapshot listeners for instant multi-user synchronization. |
| **Media Storage** | Firebase Storage | Scalable cloud bucket for incident photo attachments and user avatars. |
| **Push Notifications** | Firebase Cloud Messaging (FCM) | Low-latency system-level heads-up notifications with deep-linking intents. |
| **Generative AI** | Google Gemini API (`gemini-1.5-flash`) | Industry-leading speed and reasoning capability for natural language facility triage and structured JSON extraction. |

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
│                                                                 │
│   Warden Module         Notification Module    Profile Module   │
│   - WardenDashboard     - NotificationScreen   - ProfileScreen  │
│   - WardenDetail                                                │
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
│   - WardenRepository • NotificationRepository                   │
└────────────────────────────────▲────────────────────────────────┘
                                 │ Implements Repository Contracts
┌────────────────────────────────┴────────────────────────────────┐
│                           Data Layer                            │
│   Data Transfer Objects (DTOs) & Repositories:                  │
│   - AuthRepositoryImpl • ComplaintRepositoryImpl                │
│   - AdminRepositoryImpl • WardenRepositoryImpl                  │
│   - NotificationRepositoryImpl • GeminiAiService                │
│                                                                 │
│   Remote Services:                                              │
│   Firebase Auth │ Cloud Firestore │ Firebase Storage │ FCM SDK  │
│   Google Gemini Generative AI SDK (0.9.0)                       │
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
In-app notification records for tracking events.
```json
{
  "notificationId": "uuid_v4",
  "userId": "firebase_auth_uid",
  "complaintId": "HF-20261116-4821",
  "title": "Maintenance Staff Assigned",
  "message": "Your complaint has been assigned to Plumbing Department (Staff: Ramesh Kumar).",
  "type": "ASSIGNED",
  "isRead": false,
  "createdAt": 1731773400000
}
```

---

## 5. Genuine AI Complaint Analyzer Implementation

The AI integration uses Google's `gemini-1.5-flash` model via the **Google Generative AI Client SDK (`com.google.ai.client.generativeai`)**.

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
1. **Zero If-Else Heuristics**: Processing is conducted by the neural network, capable of understanding slang, multiple languages, and context.
2. **Initial Safety Advice**: Warns students of potential hazards (e.g. *“Turn off room MCB breaker before touching switches”*, *“Shut off the angle stop valve”*).
3. **Interactive Review**: The student can inspect the AI's deductions, accept them with one tap, or manually override any field.

---

## 6. Functional Modules Breakdown

### 1. Authentication Module
- Student self-registration capturing campus residency details (Hostel, Block, Room No).
- Role-based tabs on Login (Student, Admin, Warden) with database role matching checks.
- Password recovery via Firebase Auth email dispatch.

### 2. Student Module
- **Dashboard**: Real-time KPI summary (Total, Pending, In-Progress, Resolved).
- **Incident Reporter**: Photo capture, unique ID generator (`HF-YYYYMMDD-XXXX`), and Gemini AI preview.
- **Progress Tracker**: 5-step visual pipeline with timestamped updates and two-way follow-up communication.
- **Feedback Rating**: 1-to-5 star rating sheet for resolved complaints.

### 3. Admin Module
- **Campus Command Center**: Real-time overview of all hostel incidents across campus.
- **Urgent Issue Alert**: Red emergency banner highlighting high-priority unresolved incidents.
- **Multi-Filter Engine**: Filter dynamically by Category, Urgency, Status, and Hostel.
- **Department Dispatch**: Modal dialog to allocate specialized wings and technician names.

### 4. Warden Module
- **Hostel-Scoped Oversight**: Restricted view of complaints originating within the warden's assigned residence.
- **Block Breakdown**: Quick filter chips across Block A, Block B, Block C, and Block D.
- **Local Dispatch**: Wardens can assign local maintenance staff and update resolution statuses directly.

### 5. Notification Module
- Live unread notification counter badge on the Student Dashboard.
- Deep-linking notifications taking users directly to ticket details.
- Background heads-up FCM push notifications.

---

## 7. Security & Role-Based Access Control (RBAC)

Security is implemented in depth at both the presentation layer and the database layer:

1. **Presentation Routing**: Jetpack Compose `NavGraph` redirects users strictly to their permitted portal based on their authenticated `UserRole`.
2. **Firestore Security Rules ([firestore.rules](file:///e:/Android%20Hostel%20fix/firestore.rules))**:
   - Students are restricted to reading and writing documents where `studentId == request.auth.uid`.
   - Modifying `assignedTo`, `department`, or advancing status beyond `SUBMITTED` is restricted to users with `ADMIN` or `WARDEN` roles.
   - Profile records under `users/{uid}` can only be created by the authenticated owner.
3. **Storage Security Rules ([storage.rules](file:///e:/Android%20Hostel%20fix/storage.rules))**:
   - Uploads are strictly validated to ensure file size is under 5MB and `contentType` conforms to valid image formats (`image/*`).
4. **Secret Key Safety**: Gemini API keys are never hardcoded in source code; they are injected during Gradle builds via `local.properties`.

---

## 8. Conclusion

**HostelFix** successfully satisfies all requirements of the CSE226 capstone project. By replacing error-prone manual complaint systems with a reactive, AI-augmented, and transparent mobile platform, HostelFix establishes high standards of institutional maintenance management, rapid incident resolution, and resident safety.
