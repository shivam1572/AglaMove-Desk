# AglaMove Desk (`com.aglamove.desk`)

Multi-tenant Android app (Kotlin + Jetpack Compose) for Study Libraries, Coachings, and Institutes.

## How to Build APK via GitHub Actions (₹0)
1. Create a new repository on GitHub (e.g., `aglamove-desk`).
2. Upload all files from this ZIP directly to the root of the repository (`main` branch).
3. Go to the **Actions** tab → **Build AglaMove Desk APK**.
4. Once the build finishes (green checkmark), download **`AglaMoveDesk-debug-apk`** from Artifacts.

## Connecting Live Firebase & Notifications
1. Create a Firebase project (`aglamove-desk`).
2. Add an Android app with package name `com.aglamove.desk`.
3. Download `google-services.json` and place it inside `app/`.
4. Enable **Authentication (Email/Password)**, **Realtime Database**, and **Cloud Messaging (FCM)**.
5. Uncomment the Firebase dependencies inside `app/build.gradle.kts` and apply the `com.google.gms.google-services` plugin.
