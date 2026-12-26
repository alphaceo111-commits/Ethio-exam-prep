# ETHIO EXAM PREP

An Android-first study platform for Ethiopian Grade 12 University Entrance Exam preparation.

## Product principles
- Accurate, sourced learning content. No invented past papers or answer keys.
- Natural Science and Social Science learning paths.
- English and Amharic-ready interface architecture.
- Offline-first study access and reliable progress synchronization.
- Timed mock exams that are never interrupted by advertising.

## Initial subjects

**Natural Science:** Mathematics, English, Physics, Chemistry, Biology.

**Social Science:** Mathematics, English, Geography, History, Economics.

## Android project

The Android application is built with Kotlin, Jetpack Compose, Material 3, and a modular MVVM-friendly structure. The first milestone establishes a working app shell and navigable subject/past-paper surfaces. Production content, authentication, cloud sync, and AI tutoring must be connected to verified services before being represented as live.

## Build
Open the project in Android Studio (recent stable version), allow Gradle sync, then run the `app` configuration. A GitHub Actions workflow builds a debug APK on pushes and pull requests.

## Content integrity
Past-paper years are shown as archive categories only. Actual documents, official answer keys, explanations, sources, and publication status must be reviewed before being added. Ethiopian Calendar and Gregorian year labels must never be silently conflated.

## Brand
Deep green `#123D31`, gold `#D6A63D`, ivory `#F4F1E8`, and charcoal `#18221F`.


## Build automation
Every push to `main` runs the Android debug APK build and publishes the APK as a workflow artifact when successful.
