# HostelFix - Bulk User Onboarding Guide

Instead of manually typing users one-by-one in the Firebase Console, you can import hundreds or thousands of students, wardens, and administrators in seconds using this automated tool.

---

## How It Works in 3 Simple Steps

### Step 1: Open the CSV in Microsoft Excel or Google Sheets
Open [`scripts/users_template.csv`](users_template.csv) in Excel. It has these columns:

| fullName | email | password | role | hostelName | blockNumber | roomNumber | phoneNumber |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| Aarav Sharma | aarav.sharma@hostelfix.edu | Hostel@123 | STUDENT | BH5 | Block A | 101 | 9876543201 |
| Priya Verma | priya.verma@hostelfix.edu | Hostel@123 | STUDENT | Gargi Girls Hostel | Block B | 205 | 9876543202 |
| Dr. R. K. Verma | warden.bh5@hostelfix.edu | Hostel@123 | WARDEN | BH5 | Block A | 1 | 9876543210 |
| Chief Admin | admin@hostelfix.edu | Admin@123 | ADMIN | Campus Administration | Central | 0 | 9876543299 |

Paste your student roster into this file and save it (as CSV).

### Step 2: Run the Import Command
Open your terminal / PowerShell in the project directory and run:

```bash
python scripts/import_users.py
```

Or pass a custom CSV file:
```bash
python scripts/import_users.py path/to/my_students.csv
```

### Step 3: Done!
The script automatically:
1. Automatically reads your Firebase configuration from `app/google-services.json` (no API key setup needed).
2. Creates the **Firebase Authentication** account for each user.
3. Creates the matching **Cloud Firestore** document under `users/{UID}` with their full profile, assigned hostel, block, and room.
4. If a user already exists, it updates their Firestore details without creating duplicates.

Users can immediately open the HostelFix app and log in!
