# HostelFix – Google Play Store Publication Guide

This guide details the end-to-end procedure for building, signing, and deploying **HostelFix** to the Google Play Store as a production-grade application.

---

## 1. Prerequisites Checklist

Before publishing, ensure the following are completed:
- [x] Application compiles cleanly on **SDK 34 (Android 14)** with `minSdk = 26` (Android 8.0+).
- [x] Code obfuscation and resource shrinking enabled via ProGuard in [app/build.gradle.kts](file:///e:/Android%20Hostel%20fix/app/build.gradle.kts).
- [x] Adaptive app icons defined in `mipmap-anydpi-v26/ic_launcher.xml` and vector backgrounds.
- [x] Sensitive API keys (Gemini API key) kept out of version control and injected via `local.properties`.
- [x] Valid Google Play Developer account ($25 one-time registration fee).

---

## 2. Release Keystore Generation

Generate a production signing key using Android Studio or the JDK `keytool` CLI:

```bash
keytool -genkey -v -keystore hostelfix-release-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias hostelfix
```

Save the generated `hostelfix-release-key.jks` file securely. **Never commit this keystore or its passwords to Git.**

---

## 3. Configure Release Signing in Gradle

Add the release signing configuration into your `local.properties` (or CI environment secrets):
```properties
RELEASE_STORE_FILE=C:\\path\\to\\hostelfix-release-key.jks
RELEASE_STORE_PASSWORD=YourStorePassword
RELEASE_KEY_ALIAS=hostelfix
RELEASE_KEY_PASSWORD=YourKeyPassword
```

In `app/build.gradle.kts`, configure:
```kotlin
signingConfigs {
    create("release") {
        storeFile = file(localProperties.getProperty("RELEASE_STORE_FILE") ?: "dummy.jks")
        storePassword = localProperties.getProperty("RELEASE_STORE_PASSWORD")
        keyAlias = localProperties.getProperty("RELEASE_KEY_ALIAS")
        keyPassword = localProperties.getProperty("RELEASE_KEY_PASSWORD")
    }
}

buildTypes {
    release {
        isMinifyEnabled = true
        isShrinkResources = true
        signingConfig = signingConfigs.getByName("release")
        proguardFiles(
            getDefaultProguardFile("proguard-android-optimize.txt"),
            "proguard-rules.pro"
        )
    }
}
```

---

## 4. Build the Android App Bundle (AAB)

Google Play requires the **Android App Bundle (.aab)** format for all new releases:

In Android Studio:
1. Go to **Build** > **Generate Signed Bundle / APK...**
2. Select **Android App Bundle**.
3. Choose `hostelfix-release-key.jks`, enter aliases and passwords.
4. Select the **Release** build variant.
5. Click **Create**.

Or via Command Line:
```bash
./gradlew bundleRelease
```
The resulting `.aab` file will be generated at:
`app/build/outputs/bundle/release/app-release.aab`

---

## 5. Google Play Console Listing Configuration

### A. App Details
- **App Name**: `HostelFix - Smart Hostel Complaint System`
- **Short Description**: `Centralized hostel maintenance and AI-powered complaint management platform.`
- **Full Description**:
  > HostelFix is an intelligent campus hostel facility management system designed to streamline maintenance workflows. Students can easily report room and hostel issues, attach photo evidence, track real-time resolution pipelines, and receive AI-guided safety precautions. Hostel wardens and central administrators can monitor high-priority incidents, assign specialized maintenance technicians, and measure student satisfaction through resolution ratings.

### B. Graphic Assets
- **App Icon**: 512 × 512 px PNG (32-bit color).
- **Feature Graphic**: 1024 × 500 px JPG or PNG.
- **Phone Screenshots**: Minimum of 4 screenshots (1080 × 1920 or 1080 × 2400 px) showcasing:
  1. *Student Dashboard & Statistics*
  2. *Gemini AI Complaint Analyzer*
  3. *Complaint Tracking Timeline*
  4. *Admin Management & Department Assignment*

### C. Target Audience & Content Rating
- **Category**: Education / Productivity
- **Content Rating**: Everyone (Complete the IARC questionnaire; no mature content).
- **Target Audience**: 13+ (University and College students).

### D. Data Safety Declaration
In the Google Play Data Safety form, declare:
- **Personal Information**: Name, Email address, Phone number (Used for account management and room dispatch).
- **Photos / Media**: Uploaded voluntarily by residents for maintenance issue documentation.
- **Device Identifiers**: FCM tokens (Used strictly for push notifications regarding ticket updates).
- **Data Encryption**: All data transmitted over HTTPS (TLS 1.3) and stored in Cloud Firestore.
- **User Account Deletion**: Provide contact email or in-app option to request profile deletion.

---

## 6. Release Tracks Recommendation

1. **Internal Testing**: Upload `app-release.aab` to test with college project evaluators and peers.
2. **Closed Testing**: Validate push notifications and Firebase Storage with a 20-tester group.
3. **Production Track**: Submit for Google Play Store review. Standard review time is 24 to 72 hours.
