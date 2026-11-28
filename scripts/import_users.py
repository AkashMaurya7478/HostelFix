import os
import sys
import csv
import json
import time
import urllib.request
import urllib.error

# Resolve project paths
SCRIPT_DIR = os.path.dirname(os.path.abspath(__file__))
PROJECT_ROOT = os.path.dirname(SCRIPT_DIR)
GOOGLE_SERVICES_PATH = os.path.join(PROJECT_ROOT, "app", "google-services.json")

def load_firebase_config():
    if not os.path.exists(GOOGLE_SERVICES_PATH):
        print(f"Error: Could not locate google-services.json at {GOOGLE_SERVICES_PATH}")
        sys.exit(1)
    
    with open(GOOGLE_SERVICES_PATH, "r", encoding="utf-8") as f:
        data = json.load(f)
    
    project_id = data["project_info"]["project_id"]
    api_key = data["client"][0]["api_key"][0]["current_key"]
    return project_id, api_key

def post_json(url, payload, headers=None):
    if headers is None:
        headers = {}
    headers["Content-Type"] = "application/json"
    req = urllib.request.Request(
        url,
        data=json.dumps(payload).encode("utf-8"),
        headers=headers,
        method="POST"
    )
    with urllib.request.urlopen(req, timeout=15) as resp:
        return json.loads(resp.read().decode("utf-8"))

def patch_json(url, payload, headers=None):
    if headers is None:
        headers = {}
    headers["Content-Type"] = "application/json"
    req = urllib.request.Request(
        url,
        data=json.dumps(payload).encode("utf-8"),
        headers=headers,
        method="PATCH"
    )
    with urllib.request.urlopen(req, timeout=15) as resp:
        return json.loads(resp.read().decode("utf-8"))

def create_or_get_auth_user(api_key, email, password):
    """
    Creates user in Firebase Auth. If email already exists, signs in to retrieve UID and token.
    """
    sign_up_url = f"https://identitytoolkit.googleapis.com/v1/accounts:signUp?key={api_key}"
    payload = {
        "email": email,
        "password": password,
        "returnSecureToken": True
    }
    try:
        res = post_json(sign_up_url, payload)
        return res["localId"], res["idToken"], "CREATED"
    except urllib.error.HTTPError as e:
        err_body = e.read().decode("utf-8")
        if "EMAIL_EXISTS" in err_body:
            # Login to retrieve UID & idToken
            sign_in_url = f"https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key={api_key}"
            res = post_json(sign_in_url, payload)
            return res["localId"], res["idToken"], "EXISTING"
        else:
            raise RuntimeError(f"Auth error for {email}: {err_body}")

def write_firestore_user(project_id, id_token, uid, user_data):
    """
    Writes or updates user profile in Cloud Firestore under users/{uid}.
    """
    url = f"https://firestore.googleapis.com/v1/projects/{project_id}/databases/(default)/documents/users/{uid}"
    fields = {
        "userId": {"stringValue": uid},
        "email": {"stringValue": user_data["email"]},
        "fullName": {"stringValue": user_data["fullName"]},
        "role": {"stringValue": user_data["role"].upper()},
        "hostelName": {"stringValue": user_data.get("hostelName", "")},
        "blockNumber": {"stringValue": user_data.get("blockNumber", "")},
        "roomNumber": {"stringValue": user_data.get("roomNumber", "")},
        "phoneNumber": {"stringValue": user_data.get("phoneNumber", "")},
        "createdAt": {"integerValue": str(int(time.time() * 1000))}
    }
    headers = {"Authorization": f"Bearer {id_token}"}
    patch_json(url, {"fields": fields}, headers=headers)

def main():
    print("=" * 65)
    print("  HostelFix - Automatic Institutional Bulk User Onboarding Tool")
    print("=" * 65)

    project_id, api_key = load_firebase_config()
    print(f"Target Firebase Project: {project_id}")

    csv_path = sys.argv[1] if len(sys.argv) > 1 else os.path.join(SCRIPT_DIR, "users_template.csv")
    if not os.path.exists(csv_path):
        print(f"Error: CSV file not found at: {csv_path}")
        print("Usage: python import_users.py [path_to_users.csv]")
        sys.exit(1)

    print(f"Reading users from: {csv_path}\n")

    users_to_import = []
    with open(csv_path, "r", encoding="utf-8-sig") as f:
        reader = csv.DictReader(f)
        for row in reader:
            clean_row = {k.strip(): v.strip() for k, v in row.items() if k}
            if clean_row.get("email"):
                users_to_import.append(clean_row)

    total = len(users_to_import)
    if total == 0:
        print("No user records found in CSV.")
        return

    print(f"Found {total} user record(s) to process. Starting bulk import...\n")

    success_count = 0
    existing_count = 0
    failed_count = 0

    for idx, u in enumerate(users_to_import, 1):
        email = u["email"]
        password = u.get("password") or "Hostel@123"
        role = (u.get("role") or "STUDENT").upper()
        name = u.get("fullName") or email.split("@")[0]

        try:
            uid, id_token, status = create_or_get_auth_user(api_key, email, password)
            write_firestore_user(project_id, id_token, uid, u)

            if status == "CREATED":
                print(f"[{idx}/{total}] SUCCESS (Created) : {email} ({role}) -> UID: {uid}")
                success_count += 1
            else:
                print(f"[{idx}/{total}] UPDATED (Existing): {email} ({role}) -> UID: {uid}")
                existing_count += 1

        except Exception as e:
            print(f"[{idx}/{total}] FAILED : {email} -> {e}")
            failed_count += 1

    print("\n" + "=" * 65)
    print("  Import Complete Summary:")
    print(f"  • Newly Created Accounts : {success_count}")
    print(f"  • Existing Profile Updates: {existing_count}")
    print(f"  • Failed                  : {failed_count}")
    print(f"  • Total Processed         : {total}")
    print("=" * 65)

if __name__ == "__main__":
    main()
