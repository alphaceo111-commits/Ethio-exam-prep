# Android release and device QA checklist

A green JVM/unit-test workflow is not a substitute for a real-device release test.

## Before signing
- Confirm the release tag and version code/name are new and monotonic.
- Confirm the keystore belongs to the project owner and is backed up offline.
- Add the base64-encoded keystore and its passwords/alias only as GitHub Actions secrets:
  - ANDROID_KEYSTORE_BASE64
  - ANDROID_KEYSTORE_PASSWORD
  - ANDROID_KEY_ALIAS
  - ANDROID_KEY_PASSWORD
- Configure the Supabase client values for the release build:
  - Repository variable `SUPABASE_URL`
  - Repository secret `SUPABASE_ANON_KEY` (public client key only; never a service-role key)
- Never commit a keystore, signing password, Supabase service-role key, or production credential.

## Device matrix
Test at minimum:
- Android 7/API 24 minimum-supported device.
- Android 10/11 low-memory device.
- Android 13 device.
- Android 14/15 or later device.
- One small-screen phone and one tablet.

## Functional smoke tests
- Install clean release APK; launch, rotate, background and resume.
- Register, confirm email, sign in, sign out, request password recovery and set a new password.
- Verify account state after force-stop and device restart.
- Complete practice, retry, bookmark/unbookmark and review wrong answers.
- Start mock exam, answer, flag, background app, kill process, relaunch and verify timer/deadline.
- Let timer expire and verify server/client submission behavior.
- Sync on Wi-Fi, switch to mobile data, sync again, and verify progress/bookmarks/history on a second device.
- Confirm a different account cannot read or overwrite another student's rows.
- Open official textbook links and confirm grade/subject match the source.
- Confirm unavailable/unverified past-paper years never appear as in-app official papers.
- Check offline behavior, slow network, no network, low storage and interrupted downloads.
- Check text clipping, touch target size, font scaling, TalkBack labels and dark-screen readability.

## Release gate
Do not publish until every critical test passes on physical devices and the signed APK's package ID, version, certificate fingerprint and SHA-256 have been recorded.
