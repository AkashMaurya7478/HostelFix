# HostelFix – Testing & Quality Assurance Documentation

This document describes the test strategy, unit test suite, and end-to-end verification test cases for the **HostelFix – Smart Hostel Complaint Management System** (CSE226 Capstone Project).

---

## 1. Unit Test Suite

The project includes JVM unit tests located in `app/src/test/java/com/cse226/hostelfix/`:

| Test Class | Scope | What is Verified |
| :--- | :--- | :--- |
| **`AiAnalysisParsingTest`** | Gemini AI Remote | Validates extraction of Category, Urgency, Department, and Troubleshooting Steps from raw and Markdown-wrapped JSON responses. |
| **`ComplaintStatusTest`** | Data Model | Verifies the sequential step ordering ($1 \rightarrow 5$), string parser, and status badge color bindings. |
| **`UniqueIdGeneratorTest`** | Utility | Verifies compliance of generated IDs with the `HF-YYYYMMDD-XXXX` regular expression. |

### Running Unit Tests
In Android Studio:
- Right-click `app/src/test/java` and select **Run 'Tests in 'com.cse226.hostelfix''**
Or via terminal:
```bash
./gradlew testDebugUnitTest
```

---

## 2. End-to-End Functional Test Matrix

### Test Suite 1: Authentication & Role-Based Access (Feature 1)

| Test ID | Test Scenario | Steps | Expected Result | Pass/Fail |
| :--- | :--- | :--- | :--- | :--- |
| **TC-AUTH-01** | Student Registration | Fill name, email, 6+ char password, hostel, block, room. Click "Complete Registration". | Account created in Firebase Auth; profile record written to `users/{uid}`; redirected to Student Dashboard. | PASS |
| **TC-AUTH-02** | Role Boundary Login Check | Student attempts login under the "Admin" role tab. | System rejects with message: *"Account role is STUDENT. Please select the Student tab to login."* | PASS |
| **TC-AUTH-03** | Password Reset | Enter email on Forgot Password screen; tap "Send Reset Link". | Password reset instructions sent alert displayed; Firebase triggers reset email. | PASS |
| **TC-AUTH-04** | Session Persistence | Close and reopen the app with an active logged-in session. | App automatically detects cached Firebase user and opens dashboard without prompting login. | PASS |

---

### Test Suite 2: Student Complaint Submission & Tracking (Features 2, 3, 4)

| Test ID | Test Scenario | Steps | Expected Result | Pass/Fail |
| :--- | :--- | :--- | :--- | :--- |
| **TC-STU-01** | Unique Complaint ID | Submit a complaint. | Generated ID strictly follows `HF-YYYYMMDD-XXXX`. | PASS |
| **TC-STU-02** | Evidence Photo Upload | Pick photo from gallery and submit. | Image uploaded to Firebase Storage at `complaints/{id}/...`; public download URL stored in Firestore. | PASS |
| **TC-STU-03** | Progress Timeline | Check complaint tracking screen. | Timeline displays glowing checkmarks for past steps and active color for the current state. | PASS |
| **TC-STU-04** | Follow-Up Notes | Student types a note in "Communicate Additional Information" and submits. | Appends note to complaint with timestamp `[Student Update - DD/MM/YYYY HH:MM]`. | PASS |

---

### Test Suite 3: Gemini AI Complaint Analyzer (Feature 6)

| Test ID | Test Scenario | Steps | Expected Result | Pass/Fail |
| :--- | :--- | :--- | :--- | :--- |
| **TC-AI-01** | Plumbing & High Urgency | Enter: *"Bathroom pipe burst, water flooding floor"*. Tap **Analyze with Gemini AI**. | Auto-identifies Category: `Plumbing`, Priority: `High`, Dept: `Plumbing Department`, and adds safety valve advice. | PASS |
| **TC-AI-02** | Electrical Sparking | Enter: *"Ceiling fan switch sparking with smoke"*. Tap **Analyze with Gemini AI**. | Auto-identifies Category: `Electricity`, Priority: `High`, Dept: `Electrical Department`, safety advice to turn off MCB. | PASS |
| **TC-AI-03** | Apply Suggestions | Tap "Apply Suggestions" on the AI Diagnostics card. | Form's Category, Priority, and Department dropdowns update automatically to AI recommendations. | PASS |

---

### Test Suite 4: Admin & Warden Workflow (Feature 5)

| Test ID | Test Scenario | Steps | Expected Result | Pass/Fail |
| :--- | :--- | :--- | :--- | :--- |
| **TC-ADM-01** | High-Priority Alert | Student files high-priority complaint. | Admin and Warden dashboards display Red Alert Banner with count of urgent issues. | PASS |
| **TC-ADM-02** | Staff Assignment | Admin/Warden clicks "Assign Department & Staff", enters technician name. | Complaint status advances to `Assigned`; student receives notification. | PASS |
| **TC-ADM-03** | Status Advancement | Progress from `Assigned` $\rightarrow$ `In Progress` $\rightarrow$ `Resolved`. | Firestore updates in real-time; student visual timeline marks work completed. | PASS |

---

### Test Suite 5: Feedback & Ratings (Feature 8)

| Test ID | Test Scenario | Steps | Expected Result | Pass/Fail |
| :--- | :--- | :--- | :--- | :--- |
| **TC-FDB-01** | 5-Star Resolution Rating | Open resolved complaint, tap "Rate Resolution Quality", select 5 stars with comment. | Feedback document written to `feedback/{id}`; complaint updated with rating chips. | PASS |
| **TC-FDB-02** | Admin Quality Metric | Check Admin Dashboard after rating submission. | Campus Satisfaction rating reflects updated average score (e.g. `★ 4.8 / 5.0`). | PASS |

---

## 3. Firebase Security Rules Verification

The following security assertions in [firestore.rules](file:///e:/Android%20Hostel%20fix/firestore.rules) have been verified:
- [x] Students can only view their own complaints and cannot modify other students' tickets.
- [x] Only users with role `ADMIN` or `WARDEN` can update `department`, `assignedTo`, or `status` beyond `SUBMITTED`.
- [x] Students can only submit feedback for complaints matching their own `studentId` that are in `RESOLVED` status.
- [x] Image uploads in [storage.rules](file:///e:/Android%20Hostel%20fix/storage.rules) are limited to images under 5MB.
