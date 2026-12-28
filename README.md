# ETHIO EXAM PREP

Android WebView application for Ethiopian Grade 9–12 learning and entrance-exam preparation.

## Source baseline
Recovered from the user's `files(1).zip` and the subsequent 2.1 source package. This source includes Supabase Auth/profile and exam-progress integration, textbook catalogue, 2016–2018 E.C. entrance-paper links, verified video catalogue, and 200 offline revision notes across 13 subjects.

## Validation
Run `node tests/backend_smoke.js` and each `node tests/validate_*.js` from the project root. Run `node --check` on the JavaScript assets.

## Security
`assets/config.js` contains only the Supabase publishable client key. Never commit service-role keys, keystore files, passwords, or signing credentials.

## Android build
See `SETUP.md` and `build.sh`. The source package does not itself prove a rebuilt or device-tested APK.