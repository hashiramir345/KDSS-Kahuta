# KDSS Kahuta 3.1 — Firebase & Personalized School Assistant Update

Native Android Studio Java/XML project, package `com.kdss.portal`. Based on the latest user-supplied V3 archive. The approved navy/white/gold dashboard resources, school emblem, role selection, welcome and login screens are retained. The portal controller is refactored to route private records to one reusable native XML-based record screen and Cloud Functions. The original upload is unchanged.

**Release status:** source-code implementation for testing. This archive is not a compiled APK, a deployed backend, or a certified production release. No live Firebase data or credentials were accessed or changed. See `VERIFICATION.md` and `docs/REQUIREMENTS_STATUS.md` for evidence and limitations.

## 1. Android Studio setup (Windows)

1. Extract the archive into a new directory. Open the `KDSS_Kahuta` folder (the directory containing `settings.gradle.kts`) in Android Studio.
2. Install Android SDK Platform 35 and Android SDK Build Tools. Set **Settings > Build, Execution, Deployment > Build Tools > Gradle > Gradle JDK** to JDK 17. AGP 8.7.3 uses the Gradle 8.9 wrapper. Java source compatibility is 11.
3. `app/google-services.json` is the original Firebase Android client configuration, not a private service-account key. If using an isolated staging Firebase project, replace it with that project's client config and select the corresponding project in Firebase CLI. Register the Android app `com.kdss.portal` and its signing fingerprints in Firebase.
4. Sync Gradle. In the Android Studio terminal, run:

```powershell
.\gradlew.bat clean :app:assembleDebug :app:testDebugUnitTest
```

Expected APK path after a **successful** build: `app/build/outputs/apk/debug/app-debug.apk`. Run `:app:lintDebug` separately. Use Android Studio Run on a phone or emulator. No prebuilt APK is supplied because the available environment could not download Gradle or access the Android SDK.

## 2. Test the backend first using Firebase Emulator Suite

Requirements: Node.js 22, Java suitable for the Firebase emulators, Firebase CLI, and the Firebase Android client configuration for the selected project. Install the CLI locally if necessary. All credentials must stay on your own machine.

From the project folder:

```powershell
cd functions
npm ci
npm test
cd ..
firebase emulators:start --only auth,firestore,functions
```

The original `.firebaserc` selects `kdss-school-management`. For emulator testing, use a fresh local dataset; do not point seed scripts at live services. Auth uses port 9099, Firestore 8080, Functions 5001. To seed isolated local test accounts, leave the emulator terminal open and in a separate PowerShell window run (replace the placeholder with a temporary password of at least 12 characters, and never share it):

```powershell
$env:FIREBASE_AUTH_EMULATOR_HOST='127.0.0.1:9099'
$env:FIRESTORE_EMULATOR_HOST='127.0.0.1:8080'
$env:KDSS_SEED_PASSWORD=Read-Host 'Enter a temporary emulator-only password'
node functions\seed-emulator.js
Remove-Item Env:KDSS_SEED_PASSWORD
```

The seed script requires both exact emulator hosts; it refuses to seed live Firebase. It creates these account IDs with your chosen temporary password, not the old hardcoded passwords:

| Portal | Campus ID |
|---|---|
| Student | STU-101 |
| Teacher | TCH-201 |
| Parent | PARENT |
| Administrator | ADM-001 |

The student is linked to `STU-101`, class `C10A`, subject `MATH10`. Teacher and parent relationships are seeded. The test admin has explicit `finance` permission. No attendance, marks, fees, messages or official notices are invented by the seed script; enter test data using portal forms. Use a fresh dataset if the previous emulator contains these Campus IDs under different email addresses.

### Connect Android to the emulators

Debug builds default to **live Firebase** unless `kdssEmulatorHost` is supplied. To use the Android Studio emulator, add the following line to your local `gradle.properties`, sync and rebuild:

```properties
kdssEmulatorHost=10.0.2.2
```

For a physical Android phone connected with USB debugging, use ADB reverse and set `kdssEmulatorHost=127.0.0.1`:

```powershell
adb reverse tcp:9099 tcp:9099
adb reverse tcp:8080 tcp:8080
adb reverse tcp:5001 tcp:5001
```

Alternatively build using `-PkdssEmulatorHost=10.0.2.2` (or the appropriate host). Remove the property to test the staging/live backend. HTTP cleartext is only enabled for debug builds. Release always uses live HTTPS and Play Integrity App Check.

### App Check and Gemini

Debug builds install the Firebase debug App Check provider. Register the debug token printed by Firebase in Logcat with the **same** Firebase project, under App Check > Manage debug tokens. Keep the token private. Release builds install Play Integrity; register the real signing fingerprints, configure its provider and verify attestation on the intended distribution channel. App Check is deliberately enforced on every callable, not silently bypassed.

For local general Gemini questions, create a private `functions/.secret.local` on your own computer containing `GEMINI_API_KEY=your_actual_key` and restart Functions. Never commit or upload this file. Record-backed questions (e.g. attendance and fee balances) are calculated on the server and do not need a Gemini API request, although the callable's secret binding still needs emulator configuration. Model parameter `GEMINI_MODEL` defaults to `gemini-2.5-flash` and can be changed to an enabled compatible model in your private server configuration. Gemini service access, quotas and possible charges depend on your account/project.

## 3. Staging / live deployment (only after local tests)

Do not overwrite a school's existing database or deployed functions before backing them up and reviewing the migration. The Android client config, Auth users and Firestore data must all belong to the same selected Firebase project. Use an isolated staging project first. Enable Email/Password Auth, Firestore and App Check. Set up Cloud Functions billing if required by Firebase.

- In the Firebase project settings, obtain the appropriate **Firebase web API key** for server-side Identity Toolkit password verification. It is distinct from the Gemini API key. Configure `AUTH_WEB_API_KEY` in a local, ignored `functions/.env.<project-id>` file; `GEMINI_MODEL` may also be set there. Never commit these files.
- Set the Gemini secret from your own terminal (the CLI prompts for the value): `firebase functions:secrets:set GEMINI_API_KEY --project <staging-project-id>`.
- Run `npm ci` and `npm test` in `functions/`, then deploy the staged backend only after authorization: `firebase deploy --only functions,firestore:rules --project <staging-project-id>`.
- The backend runtime account needs appropriate Firebase Admin/Auth and Firestore permissions, including the ability to mint custom tokens. Do not grant Android clients Admin SDK credentials.
- Configure App Check and confirm requests pass without weakening security. Direct Firestore reads/writes are intentionally denied; the app uses authenticated callable endpoints. This replaces the earlier mismatched direct-client design.
- Existing users must have a trusted Firestore `users/{firebaseUid}` document matching their Auth account, active role and normalized Campus ID. Use the migration checklist in `docs/DATA_MODEL.md`. The first admin must be established by an authorized Firebase operator. Admin creation and finance permission assignment are not self-service.

## 4. User workflow

- Admin: create classes and subjects, provision accounts or approve admission/teacher applications. Use record IDs shown in the cards when linking classes, subjects and students. Set finance access only by a trusted operator. Account management can disable/reactivate non-admin accounts and update parent/teacher relationships.
- Teacher: create class assignments, mark attendance, enter examination marks (draft until admin publishes), upload approved resource *links*, inspect assigned records and communicate with linked parents.
- Student: view their own records, submit assignment work references, use the practice quiz, and access the assistant. Parent: view linked child data only, leave requests and authorized communication.
- School Assistant: available from all four dashboards. Ask `What is my attendance?`, `What are my marks?`, or `What fees are due?` after real records have been entered. The backend enforces role/relationship scope, and record answers do not rely on Gemini arithmetic. General questions use published notices/policies plus recent general conversation. History is stored on the server by UID and permission scope. A changed private-record answer is withheld rather than restoring obsolete data. New chat and history are supported, and voice input is reviewed before sending.

## 5. Verification and remaining work

`VERIFICATION.md` lists the checks actually performed. `docs/REQUIREMENTS_STATUS.md` lists implemented source changes and remaining work. `docs/DATA_MODEL.md` describes the central schema and migration. `docs/DEVICE_TEST_PLAN.md` provides acceptance tests. The current source is not intended for real school data until live integration, rule/permission and device tests have passed. In particular, file attachments, multi-image gallery uploads, school-specific syllabus/quiz content, PDF challans, secure QR verification, FCM, live transport tracking and migration of previous device-only records need further work. The native record forms are functional source-level workflows but use manual record IDs and bounded lists rather than polished domain-specific selectors or full pagination. Preserve a backup of the old installation and source before upgrading.
