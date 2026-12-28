# ETHIO EXAM PREP — Build and integration status

## Source updates in this package
- Claude-provided WebView Android shell and visual assets retained.
- Supabase Auth REST integration, profile persistence, exam-attempt history and bookmarks retained.
- Registration stream selection (Natural / Social) now persists through Auth metadata and the profile record.
- Published past papers are loaded from the live Supabase `papers` table for the signed-in student's grade and stream. Only HTTPS source URLs are opened.
- Grade 9–12 textbook catalogue: 34 entries (10 / 11 / 5 / 8 by grade), linking to the listed external PDF pages.
- Video catalogue: 8 exact embedded video IDs; topic searches are explicitly presented as searches, not verified videos.

## Verified checks
Run from this folder:

```sh
node tests/backend_smoke.js
node tests/validate_questions.js
node tests/validate_textbooks.js
node tests/validate_videos.js
node --check assets/app.js
node --check assets/backend.js
```

All four test scripts and both JavaScript syntax checks passed in the current environment.

## Live Supabase checks (2026-12-28)
- Project `ethio-exam-prep` (`dsuxcwhybfqonpitpbun`) reports `ACTIVE_HEALTHY`.
- The expected profile, student bookmark, student exam attempt, subject, question, and paper tables exist with RLS enabled.
- `papers`, `questions`, and `subjects` currently contain zero rows. Therefore the app correctly shows an empty past-paper library until verified content is published; this package does not invent official exam papers or answer keys.
- No Storage buckets currently exist, so this build does not fabricate a Storage PDF URL.

## Not yet verified / release blockers
- Android APK has **not** been rebuilt from this updated source in this environment: Android SDK platform 23, `aapt`, `dalvik-exchange`, `zipalign`, and `apksigner` are not installed here.
- Real-device sign-up, email confirmation, sign-in, password recovery, logout, PDF download, and network-failure flows still need end-to-end testing. The current runtime cannot reach the project's public Supabase HTTP endpoint, and the project has no test users, so a real authenticated device flow cannot be truthfully marked passed.
- Supabase password recovery currently sends the recovery email; the app does not yet complete a password-reset deep-link screen. This remains a release blocker.
- The 34 textbook entries are catalogue links; PDF files are not bundled for offline use.
- Only the small bundled practice-question set is available until approved question content is added to Supabase.

Do not distribute the older Claude APK as if it contained these 1.7 source updates.

## 1.9 Supabase integration hardening
- Applied live migration `ethio_auth_metadata_and_rpc_permissions_hardening` to project `dsuxcwhybfqonpitpbun`.
- Verified all four privileged exam RPCs deny `anon` execution and allow `authenticated` execution. The Supabase security linter still reports these four as warnings because authenticated execution of SECURITY DEFINER functions is intentional for this server-scored exam workflow; the functions validate the signed-in user and session ownership.
- Signup profile trigger now accepts the app's `name` metadata as well as `display_name`.
- App exam completion now syncs question-level progress in addition to the exam summary, with retry-stable IDs.
- Automated source tests pass; live authenticated HTTP/device tests and a rebuilt APK remain unverified.

## 1.10 textbook and entrance-paper library
- Textbook screen covers the 34 currently listed Grade 9–12 catalogue entries (G9 10, G10 11, G11 5, G12 8), with corrected provider detail links and a complete-catalogue fallback. These are source catalogue links, not locally bundled PDFs; the provider currently lists only five titles for Grade 11.
- Past Papers screen now directly lists 2016–2018 E.C. Grade 12 entrance-paper collections: 2016 (28 papers, 10 subjects, 2,064 answered questions), 2017 (29 papers, 9 subjects, 2,042 answered questions), and 2018 (45 papers, 9 subjects, 3,632 answered questions). Total: 102 papers and 7,738 answered questions. The source pages provide separate question and answer/explanation PDFs.
- 2019 E.C. is intentionally excluded because it has not been released.
- These are external source links; paper PDFs are not copied into Supabase or bundled in the APK. The Supabase-hosted paper section remains available for additional admin-published content.
- Validation: `node tests/validate_papers.js` passes; all existing source smoke/catalogue tests and JS syntax checks pass.

## 2.1 — Short Notes integration
- Added `assets/short-notes.js` with exactly 200 concise revision notes across 13 subjects.
- Grade distribution: Grade 9: 52 notes; Grade 10: 52; Grade 11: 52; Grade 12: 44. Mathematics has 20 notes; each of the other 12 subjects has 15.
- The Learn screen now links to a Short Revision Notes screen with grade selection, subject selection and live keyword filtering. The notes are bundled locally and are available offline.
- Validation: `tests/validate_short_notes.js` passes; all previous question, textbook, paper, video and backend smoke tests pass; `node --check assets/app.js`, `assets/backend.js` and `assets/short-notes.js` pass.
- Android APK rebuild is not claimed: this environment does not have `aapt`, `dalvik-exchange`, `zipalign` or `apksigner`. The updated source package is ready for the project's Android build environment; an APK still needs to be compiled and device-tested there.