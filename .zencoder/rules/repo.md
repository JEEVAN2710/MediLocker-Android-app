# MediLocker — Repository Overview

## Project
- **Package/Namespace**: `com.example.medilocker`
- **Android SDK**: compileSdk=36, targetSdk=36, minSdk=24
- **Language**: Java (Java 11 compatibility)
- **Build System**: Gradle (Kotlin DSL)
- **View Binding**: Enabled

## Modules
- **app**: Single Android application module

## Key Files
- **Gradle**:
  - `build.gradle.kts` (root and app)
  - `gradle/libs.versions.toml`
- **Manifest**: `app/src/main/AndroidManifest.xml`
- **Navigation**: `app/src/main/res/navigation/mobile_navigation.xml`
- **Resources**: `app/src/main/res/...`

## Notable Source Structure
- `app/src/main/java/com/example/medilocker/`
  - `MainActivity.java`
  - `ui/`
    - Fragments: `HomeFragment.java`, `GalleryFragment.java`, `SlideshowFragment.java`, `NfcFragment.java`, `RecordsFragment.java`, `PatientsFragment.java`, `SettingsFragment.java`, `AppointmentsFragment.java`
    - ViewModels (by feature): `home/HomeViewModel.java`, etc.
  - `data/`
    - `local/` (Room): `AppDatabase.java`, `dao/`, `entity/`
    - `remote/` (Retrofit): `ApiClient.java`, `remote/api/`

## Resources
- `res/layout/`:
  - Screens: `activity_main.xml`, `content_main.xml`, `app_bar_main.xml`
  - Fragments: `fragment_home.xml`, `fragment_gallery.xml`, `fragment_slideshow.xml`, `fragment_records.xml`, `fragment_patients.xml`, `fragment_settings.xml`, `fragment_appointments.xml`, `fragment_nfc.xml`
- `res/values/`: `colors.xml`, `dimens.xml`, `strings.xml`, `themes.xml`
- `res/menu/`: `activity_main_drawer.xml`, `main.xml`
- `res/xml/`: `backup_rules.xml`, `data_extraction_rules.xml`, `network_security_config.xml`

## Dependencies (high-level)
- AndroidX AppCompat, Material, ConstraintLayout
- Lifecycle (LiveData/ViewModel)
- Navigation (fragment + ui)
- Room (runtime + compiler via `annotationProcessor`)
- Retrofit + Gson converter
- OkHttp + Logging Interceptor
- WorkManager
- Testing: JUnit, AndroidX Test, Espresso

## Build & Run
1. Open in Android Studio (2025.1+ recommended) and let Gradle sync.
2. Select a device/emulator and click Run.
3. CLI (PowerShell example):
   - Build debug: `./gradlew :app:assembleDebug`
   - Install on connected device: `./gradlew :app:installDebug`

## Coding Notes
- Use `com.example.medilocker.R` (avoid importing `android.R`).
- ViewBinding is enabled; prefer binding over `findViewById` in activities/fragments.
- Room in Java requires `annotationProcessor` for the compiler (already configured).

## Troubleshooting
- **Resource not found (e.g., R.layout.* cannot be resolved)**:
  1) Sync Gradle; 2) Clean Project; 3) Rebuild; 4) Check Build window for "Android resource linking failed" details; 5) Ensure file is in the correct `res/` folder and named in lowercase with underscores; 6) Delete `app/build/` and rebuild; 7) Invalidate Caches / Restart.
- **R import issues**: Remove `import android.R;` from Java files; keep only `com.example.medilocker.R`.
- **Room schema/compiler errors**: Verify entities/DAOs and that `annotationProcessor(libs.room.compiler)` is present.
- **Network (cleartext)**: App allows cleartext (`usesCleartextTraffic=true`) and custom `network_security_config.xml`—adjust for production.

## Manifest Highlights
- Launch Activity: `.ui.LoginActivity`
- Main Activity: `.MainActivity` (Theme without ActionBar)
- NFC: `.ui.NfcActivity` declared; NFC feature optional.

## Navigation
- Graph: `res/navigation/mobile_navigation.xml` defines destinations for drawer/navigation components.

---
This file is maintained to speed up assistance and onboarding. Update when adding modules, major dependencies, or navigation changes.