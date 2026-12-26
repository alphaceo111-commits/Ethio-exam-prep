# ETHIO EXAM PREP

An Android-first Ethiopian secondary-school learning and examination-preparation app for Grades 9–12.

## Product principles
- Accurate, sourced learning content. No invented official past papers or answer keys.
- Grade 9–10 general secondary subject navigation.
- Grade 11–12 Natural Science and Social Science subject paths.
- Offline-first practice and device-local progress until cloud sync is configured.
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
- Official papers and textbook content are not shown as available until verified files are imported.

## Not yet complete — release blockers

- Real account registration/login and account recovery.
- Supabase project connection, live database migrations and cloud progress sync.
- Verified Grade 9–12 textbook PDFs, chapter content and curriculum-aligned lessons. A source catalogue now links to a limited set of Ministry-hosted/regionally hosted books and shows verified English chapter outlines for Grades 9 and 10; older 2020 archive PDFs are marked edition-check-required.
- A sufficiently comprehensive, reviewed practice-question bank for every listed subject.
- Verified official past examination papers and answer keys through 2018 EC.
- Admin content-management workflow and moderation.
- Full Amharic and Afaan Oromoo localization.
- Production release signing, release build workflow and device-level QA.

Supabase Auth and PostgREST client code is present, and the app reads `SUPABASE_URL` plus `SUPABASE_ANON_KEY` from Gradle properties or environment variables at build time. The SQL migrations are committed under `supabase/migrations`, but they have **not** been applied to a live Supabase project and no live project credentials are available in this repository. Therefore live registration, email delivery, recovery links, cloud sync, row-level-security behavior and cross-device merging remain unverified. Local history is currently single-account-per-device for sync safety; signing into a different account will not upload the first account’s local records. Do not place a service-role key in the Android app. Until the live project is configured and tested, local SQLite remains the reliable store.

## Android project and verification

- Application ID: `et.ethioexamprep`
- Minimum Android SDK: 24
- Compile SDK: 37
- Target SDK: 35
- Java/Kotlin target: 17

GitHub Actions runs Android unit tests and assembles a **debug APK** on pushes and pull requests. A separate tag-triggered signed-release workflow is defined, but it will run only after the four GitHub Actions secrets `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`, the `SUPABASE_URL` repository variable and the `SUPABASE_ANON_KEY` secret are configured. The private keystore must never be committed to Git. No production-signed APK has been generated yet.

## Archive integrity

The archive currently lists 2016, 2017 and 2018 EC. The 2019 EC examination corresponds to 2026 GC and is marked as not yet released. Archive year cards are categories only; no official paper is claimed to be available until the actual document and its answer key/source have been reviewed and imported.

## Brand

- Deep green: `#123D31`
- Gold: `#D6A63D`
- Ivory: `#F4F1E8`
- Charcoal: `#18221F`
