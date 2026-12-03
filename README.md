# Honeywell UDC2500 Simulator — corrected project

This is a fresh Android Studio project for an offline, educational UDC2500-style simulator. It is a training aid only; it does not connect to a real controller or plant.

## What's corrected

- Fixed a Kotlin syntax error in the configuration value display (`MainActivity.kt`).
- Kept the Kotlin source files in their proper Android source folder:
  `app/src/main/java/com/example/udc2500sim/`
- Added a GitHub Actions workflow at `.github/workflows/android.yml` so the project can build a debug APK in GitHub Actions.
- Removed any dependency on extracting a ZIP from inside another ZIP. Upload the **contents of this project** to the repository root.

## Build on GitHub using a phone

1. Download and extract this ZIP using RAR or your file manager.
2. Open the extracted `UDC2500Simulator-Corrected` folder. You should see `app`, `docs`, `build.gradle.kts`, `settings.gradle.kts`, and `.github`.
3. In your GitHub repository, upload the **contents inside** `UDC2500Simulator-Corrected` (not the ZIP file itself and not the outer folder as a single ZIP).
4. Make sure `.github/workflows/android.yml` is uploaded at exactly that path in the repository.
5. Commit the uploaded files to the `main` branch.
6. Open the repository's **Actions** tab. Select **Build UDC2500 Simulator APK** and, if needed, tap **Run workflow**.
7. When the run succeeds, open the completed run and download the artifact named **UDC2500-Simulator-APK**. Extract the artifact ZIP; inside it is the `.apk` file.

## Android Studio build

Open this project folder in Android Studio, allow Gradle sync, then select **Build > Build Bundle(s) / APK(s) > Build APK(s)**. The debug APK is created at `app/build/outputs/apk/debug/app-debug.apk`.

## Requirements

- Android Studio with Android SDK Platform 35 for local builds.
- JDK 17 and Gradle 8.9 (the GitHub workflow configures these automatically).
- Internet is needed for the first dependency download/build. The installed simulator itself is designed to work offline.

## Important

The simulator models selected front-panel and configuration behaviors. It is not a complete reproduction of every UDC2500 firmware feature, and values/menus can vary by controller hardware and configuration. Use the supplied Honeywell product manual as the reference for real controller procedures. Never use this training app to operate, commission, or change settings on a live process.
