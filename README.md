# ETHIO EXAM PREP

Android WebView application for Ethiopian Grade 9–12 learning and entrance-exam preparation.

## Source baseline
Recovered from the user's `files(1).zip` and the subsequent 2.1 source package. This source includes Supabase Auth/profile and exam-progress integration, textbook catalogue, 2012–2018 E.C. entrance-paper links, verified video catalogue, and 200 offline revision notes across 13 subjects.

## Validation
Run `node tests/backend_smoke.js` and each `node tests/validate_*.js` from the project root. Run `node --check` on the JavaScript assets.

## Security
`assets/config.js` contains only the Supabase publishable client key. Never commit service-role keys, keystore files, passwords, or signing credentials. The Ethiopian National ID is stored only on the registering Android device: AES-256-GCM encryption uses a key protected by Android Keystore, with ciphertext in private app storage. It is excluded from Supabase Auth metadata, profile rows and WebView localStorage. Clearing app data or uninstalling removes it; it does not sync to another device.

## Grade 9–12 textbook library
The app includes a searchable Grade 9–12 textbook library with the 34 currently listed titles (Grade 9: 10, Grade 10: 11, Grade 11: 5, Grade 12: 8). Students can switch grades, search by subject and open the matching provider-hosted PDF page. The source page attributes the materials to the Ethiopian Ministry of Education; PDFs are not copied into this repository. Internet is required to open/download them.

## Android build
See `SETUP.md` and `build.sh`. The source package does not itself prove a rebuilt or device-tested APK.