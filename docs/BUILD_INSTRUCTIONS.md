# SALATI V8 (`8.0.0`) — Build Instructions (Klencod IDE & Android Studio)

## Toolchain Requirements
- **Application ID**: `com.salatipro`
- **Version**: `8.0.0` (`versionCode = 8`)
- **Android Gradle Plugin (AGP)**: `8.6.1`
- **Kotlin**: `2.0.21`
- **Compose BOM**: `2024.09.03`
- **JDK**: Java 17
- **SDK**: `compileSdk = 34`, `targetSdk = 34`, `minSdk = 26`

## Option A — Klencod IDE (GitHub Actions APK Build)
1. Extract `SALATI_V8_COMPLETE.zip` and open the `salati_pro` project folder in Klencod IDE.
2. Every file in the archive is verified `<= 180 KB` for reliable GitHub batch uploading.
3. Trigger **Build APK (Android Kotlin)** via GitHub Actions; the workflow uses JDK 17 and Gradle to build `app-debug.apk`.

## Option B — Android Studio / Local Command Line
1. Extract `SALATI_V8_COMPLETE.zip` and open `salati_pro/` in Android Studio (Ladybug / Koala or newer with JDK 17).
2. Let Gradle sync download dependencies from Maven Central & Google Maven.
3. Run unit tests:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ```
4. Build debug APK:
   ```bash
   ./gradlew :app:assembleDebug
   ```
5. Output APK path: `app/build/outputs/apk/debug/app-debug.apk`.
