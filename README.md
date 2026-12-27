# ETHIO EXAM PREP

An Android-first Ethiopian secondary-school learning and examination-preparation app for Grades 9–12.

## Product principles
- Accurate, sourced learning content. No invented official past papers or answer keys.
- Grade 9–10 general secondary subject navigation.
- Grade 11–12 Natural Science and Social Science subject paths.
- Offline-first practice with device-local persistence and optional account-based cloud synchronization.
- Timed mock examinations with persistent answers and deadlines.
- No advertising interruptions during examinations.

## Curriculum navigation

The current in-app subject navigation follows the FDRE Ministry of Education's public secondary-school fact sheet:
- Grades 9–10: English, Mathematics, Information Technology, Physics, Chemistry, Biology, Geography, History, Civics Education, Economics, Native Language, Health and Physical Education, with optional Federal Language, Foreign Language and Performing/Visual Arts.
- Grades 11–12 Natural Science: English, Mathematics, Physics, Chemistry, Biology, Information Technology and Agriculture.
- Grades 11–12 Social Science: English, Mathematics, Geography, History, Economics and Information Technology.

Official reference: [FDRE Ministry of Education — Educational Fact Sheet](https://moe.gov.et/about/fact-sheet).

This is a navigation baseline, not proof that every regional language option or textbook edition has been imported. Schools and regions may have different language offerings.

## Implemented Android MVP

Built with Kotlin, Jetpack Compose and Material 3.

- Five-tab navigation with Study in the center.
- Grade and stream selection with subject overview pages.
- Subject-specific practice availability labels.
- Original starter questions with explanations, bookmarking and retry.
- Timed 8-question mixed mock exams with balanced subject selection.
- Question navigator, answer changes, flagging, submission and answer review.
- Local SQLite persistence for answers, bookmarks, practice history and mock-exam history.
- Mock-exam answer and absolute-deadline recovery after app interruption.
- Local profile statistics, recent activity and revision center.
- Ethiopian examination archive categories through 2018 EC; 2019 EC is marked coming soon.
- Textbook source catalogue with verified 2022/2023 Ministry-published English, Physics, Citizenship Education, Economics and History titles where identified; older archive links are clearly marked as edition-check-required.
- External Grade 12 paper listings for 2016–2018 EC are linked with provider-reported coverage counts; these are not represented as official Ministry/EAES documents or as papers imported into the app.

## Not yet complete — release blockers

- Live Supabase database migrations are now applied. Email provider/redirect configuration and end-to-end verification of registration, email confirmation, login, password recovery and sign-out remain outstanding.
- Live cloud-sync verification across two or more real accounts/devices, including conflict/retry tests against Supabase RLS.
- Complete current-edition Grade 9–12 textbook coverage and reviewed chapter content for every listed subject. The present catalogue is partial; only selected current 2022/2023 books have identified edition metadata, and older archive PDFs are marked edition-check-required.
- A comprehensive, subject-expert-reviewed question bank for every grade, stream and listed subject. The current question set is only an original starter bank.
- Original past-paper documents and answer keys checked against EAES/Ministry records and imported with source, year, subject and stream metadata. Current links are third-party provider listings, not official-paper verification.
- Admin content-management workflow and moderation.
- Full Amharic and Afaan Oromoo localization.
- Production release signing, release build workflow and device-level QA.

Supabase Auth screens and the Kotlin Auth/PostgREST adapter are implemented. The `ethio-exam-prep` Supabase project is active in `eu-central-1`, and migrations `0001` through `0007` are applied to its database. The Android CI and signed-release workflows inject the project's public Supabase URL and publishable key at build time; these are public client credentials, never service-role secrets. The auth-user profile trigger and `public.profiles.username` constraint are present in the live schema. Cloud progress code synchronizes answer events, bookmarks and exam attempts; local writes and remote merges are designed for idempotent replay. However, email delivery, confirmation deep links, password recovery, sign-out, RLS behavior and multi-device conflict handling still require end-to-end tests using real accounts. The live database currently has no student profile records or learning-content rows, so a successful schema migration must not be mistaken for populated content or tested authentication. Local SQLite remains the reliable fallback until those workflows pass. Do not place a service-role key in the Android app.

## Android project and verification

- Application ID: `et.ethioexamprep`
- Minimum Android SDK: 24
- Compile SDK: 37
- Target SDK: 35
- Java/Kotlin target: 17

GitHub Actions runs Android unit tests and assembles a **debug APK** on pushes and pull requests. Emulator smoke tests verify the branded launch, unauthenticated login gate and registration form on Android API 35. Hosted emulator startup has been unstable on the Ubuntu 26.04 image; CI is pinned to Ubuntu 24.04 while emulator reliability is re-established. A passing emulator run does not replace physical-device QA. A separate tag-triggered signed-release workflow is defined, but it will run only after the four GitHub Actions secrets `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`,  The private keystore must never be committed to Git. No production-signed APK has been generated yet. The latest successful workflow produced a debug APK only.

## Archive integrity

The archive currently lists 2016, 2017 and 2018 EC. The 2019 EC examination corresponds to 2026 GC and is marked as not yet released. Archive year cards are categories only; no official paper is claimed to be available until the actual document and its answer key/source have been reviewed and imported.

## Brand

- Royal navy: `#071B4A`
- Gold: `#D6A63D`
- Ivory: `#F4F1E8`
- Deep blue: `#0B2D78`
