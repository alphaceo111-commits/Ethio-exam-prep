# ETHIO EXAM PREP — Product Master Specification

## Product promise
A Grade 12 Ethiopian University Entrance Examination preparation platform for daily study, verified archive access, original practice, realistic timed examinations, revision, and measurable progress. It is not a PDF-only reader.

## Non-negotiable content integrity
- Never invent an official examination paper, answer key, year, source, mark allocation, or official explanation.
- Every archive record stores the source title/URL or physical provenance, subject, stream, examination type, original year, calendar system (Ethiopian or Gregorian), verification status, and reviewer.
- Keep original PDF files immutable. Corrections to metadata are versioned; never silently relabel a paper.
- Only reviewed and approved questions can enter the verified exam bank.
- Original editorial questions must be labeled as original practice, not past-paper questions.
- Missing papers remain visibly unavailable rather than being replaced by fabricated content.

## Student application
### Entry and identity
Splash/branding; English and Amharic onboarding; grade and stream selection; email registration/login/recovery; optional Google sign-in; guest mode; profile; cross-device account sync; privacy and account deletion.

### Learning
Natural Science: Mathematics, English, Physics, Chemistry, Biology.
Social Science: Mathematics, English, Geography, History, Economics.
Each subject supports curriculum chapters/topics, notes, formulas, definitions, worked examples, revision material, topic tests, chapter tests, and subject tests. Grade 9–11 expansion must be possible without changing the core data model.

### Archive and study files
Archive filters: year, calendar system, exam type, level, stream, subject, and session. Each record can include original PDF, answer key, verified explanation, marks, duration, download/offline availability, bookmark, and conversion into practice only where question transcription has been checked against the source.

### Question bank and practice
Question types include single/multiple choice, image/diagram/table/graph, mathematical notation, passages, and per-question instructions. Required metadata: stable ID, subject, chapter, topic, difficulty, marks, answer(s), explanation, source/provenance, and review status.
Practice modes: quick, topic, chapter, subject, past-paper, weakness, random, and challenge. Configurable count, difficulty, timer, and immediate/delayed explanations.

### Mock examination
Full-screen timed mode; question navigator; answered/unanswered/flagged states; answer changes; clear answer; autosave; interruption recovery; submission confirmation; auto-submit at zero; no answer reveal before submission. Result includes score, marks, percentage, correct/incorrect/unanswered, elapsed time, subject/topic breakdown, and detailed answer review. Server validation is authoritative for synchronized official assessments; local offline exams must be marked as locally completed until synced.

### Student progress
Dashboard with real values only; bookmarks; incorrect-answer revision; collections and notes; study planner/calendar; goals and reminders; weekly/monthly analytics; weak-topic recommendations; downloads manager; achievements and optional privacy-controlled leaderboard; notification preferences; help/legal/support.

### AI tutor
Server-mediated only. AI responses are clearly labeled as AI-generated and never as official keys. Protect student data, enforce quotas, log failures safely, and provide an offline-unavailable state rather than a fake response.

## Admin web platform
Separate authenticated React/TypeScript admin. Role-based access and audit trail. Manage users, subjects, curriculum, questions, diagrams, original papers, answer keys, explanations, announcements, reports, and publication state. Bulk CSV/Excel import must validate before publishing. Content lifecycle: Draft → Under review → Verified → Published, or Rejected. Only trusted reviewers can mark content Verified.

## Technical architecture
- Android: Kotlin, Jetpack Compose, MVVM, repository boundaries.
- Local: Room database and durable file storage; offline-first reads and queued writes.
- Backend: Supabase Auth + PostgreSQL + Storage with row-level security and server-side functions for privileged operations.
- Notifications: FCM, opt-in and preference controlled.
- AI: server-side provider integration; no client-side API secrets.
- Admin: React + TypeScript, separate deployment and admin roles.
- Sync: stable IDs, updated-at/version metadata, conflict policy that does not overwrite newer student progress, idempotent submissions, retry queue.

## Security and reliability
TLS; no embedded service-role keys; least-privilege RLS; protected admin MFA; audit logs; backups; safe file validation; signed URLs where needed; account deletion workflow; privacy-minimal analytics; crash/error monitoring; exam recovery; duplicate submission protection.

## Design system
Deep green #123D31, gold #D6A63D, ivory #F4F1E8, charcoal #18221F. Readable typography, Ethiopic font coverage, accessible contrast, large touch targets, consistent controls, responsive layouts, and reliable math/diagram rendering. No dead buttons or misleading metrics.

## Release gates
1. Build and unit/instrumentation tests pass on CI.
2. Core learning and exam flows tested on supported Android sizes.
3. Offline restart/recovery and sync conflict tests pass.
4. Content provenance and reviewer workflow verified.
5. Secrets, permissions, signing, privacy policy, and account deletion reviewed.
6. Release APK signed with a permanent protected key; debug APK is not a release.
7. No feature is described as live unless its end-to-end integration has been tested.
