# KDSS Kahuta 3.1

### Firebase-Powered School Portal & Personalized School Assistant

**Manage. Communicate. Assist. Secure.**

A native Android school management portal that combines role-based dashboards, Firebase Authentication, Cloud Functions, and a personalized School Assistant to give students, parents, teachers, and administrators secure access to their own school records.

![Android](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)
![Java](https://img.shields.io/badge/Language-Java-ED8B00?logo=openjdk&logoColor=white)
![XML](https://img.shields.io/badge/UI-Native%20XML-0A2540)
![Firebase](https://img.shields.io/badge/Backend-Firebase-FFCA28?logo=firebase&logoColor=black)
![Functions](https://img.shields.io/badge/Cloud%20Functions-Node.js%2022-339933?logo=nodedotjs&logoColor=white)
![Gemini](https://img.shields.io/badge/AI-Gemini-4285F4)
![Compile SDK](https://img.shields.io/badge/Compile%20SDK-35-blue)

---

## Table of Contents

1. [Overview](#1-overview)
2. [Key Features](#2-key-features)
3. [Portals and Modules](#3-portals-and-modules)
4. [School Assistant](#4-school-assistant)
5. [Security Architecture](#5-security-architecture)
6. [System Architecture](#6-system-architecture)
7. [Technology Stack](#7-technology-stack)
8. [Android Studio Setup (Windows)](#8-android-studio-setup-windows)
9. [Backend Testing with Firebase Emulator Suite](#9-backend-testing-with-firebase-emulator-suite)
10. [App Check and Gemini Configuration](#10-app-check-and-gemini-configuration)
11. [Staging / Live Deployment](#11-staging--live-deployment)
12. [User Workflow](#12-user-workflow)
13. [Testing and Verification](#13-testing-and-verification)
14. [Known Limitations](#14-known-limitations)
15. [Future Improvements](#15-future-improvements)
16. [Contributing](#16-contributing)
17. [License](#17-license)

---

## 1. Overview

**KDSS Kahuta 3.1** is a native Android Studio project (Java / XML, package `com.kdss.portal`) built on the latest V3 archive. It retains the approved navy / white / gold dashboard resources, the school emblem, role selection, and the welcome and login screens.

In this version the portal controller is refactored so that private records are routed to one reusable native XML-based record screen and to Cloud Functions. A personalized School Assistant is available from all four dashboards.

### Project Objectives

- Provide separate, role-based portals for students, teachers, parents, and administrators.
- Keep private school records behind authenticated, server-enforced access.
- Route all data access through Cloud Functions instead of direct client database access.
- Offer a School Assistant that answers record questions from real server data.
- Provide a documented path from local emulator testing to staging deployment.

> **Release status:** This archive is **source code for testing**. It is not a compiled APK, a deployed backend, or a certified production release. No live Firebase data or credentials were accessed or changed. See `VERIFICATION.md` and `docs/REQUIREMENTS_STATUS.md` for evidence and limitations.

---

## 2. Key Features

| Feature | Description |
|---|---|
| Role-Based Portals | Student, Teacher, Parent, and Administrator dashboards |
| Secure Authentication | Firebase Auth with server-side password verification |
| Reusable Record Screen | One native XML record screen for private records |
| Cloud Functions Backend | Authenticated callable endpoints for all data access |
| School Assistant | Role-aware assistant on all four dashboards |
| Server-Side Calculation | Attendance and fee answers computed on the server |
| Assistant History | Stored on the server by UID and permission scope |
| Voice Input | Reviewed by the user before sending |
| App Check | Enforced on every callable (debug and Play Integrity) |
| Emulator Support | Local testing with Firebase Emulator Suite |

---

## 3. Portals and Modules

### 3.1 Administrator

- Create classes and subjects.
- Provision accounts or approve admission and teacher applications.
- Link classes, subjects, and students using the record IDs shown on cards.
- Disable or reactivate non-admin accounts.
- Update parent and teacher relationships.
- Publish examination marks (teacher entries remain draft until published).
- Finance access is assigned only by a trusted operator.

### 3.2 Teacher

- Create class assignments.
- Mark attendance.
- Enter examination marks (draft until admin publishes).
- Upload approved resource links.
- Inspect assigned records.
- Communicate with linked parents.

### 3.3 Student

- View their own records.
- Submit assignment work references.
- Use the practice quiz.
- Access the School Assistant.

### 3.4 Parent

- View linked child data only.
- Submit leave requests.
- Use authorized communication.
- Access the School Assistant.

---

## 4. School Assistant

The assistant is available from all four dashboards.

**Example questions** (after real records have been entered):

- *What is my attendance?*
- *What are my marks?*
- *What fees are due?*

| Behaviour | Implementation |
|---|---|
| Access control | Backend enforces role and relationship scope |
| Record answers | Calculated on the server; do not rely on Gemini arithmetic |
| General questions | Use published notices/policies plus recent general conversation |
| History | Stored on the server by UID and permission scope |
| Changed private records | Obsolete answers are withheld rather than restored |
| Chat management | New chat and history supported |
| Voice | Voice input is reviewed before sending |

---

## 5. Security Architecture

| Layer | Approach |
|---|---|
| Data access | Direct Firestore reads/writes are intentionally denied |
| API | Authenticated callable Cloud Functions only |
| App integrity | App Check enforced on every callable, never silently bypassed |
| Credentials | No Admin SDK credentials in Android clients |
| Secrets | Local, ignored files (`.secret.local`, `.env.<project-id>`) never committed |
| Admin creation | Established by an authorized Firebase operator, not self-service |
| Finance permission | Explicit assignment by a trusted operator |
| Cleartext HTTP | Debug builds only; release uses live HTTPS and Play Integrity |

---

## 6. System Architecture

```
        Android App (Native Java / XML)
                    |
        Role Selection -> Login -> Dashboard
                    |
          Portal Controller
                    |
     +--------------+---------------+
     |                              |
Reusable Record Screen      School Assistant
     |                              |
     +--------------+---------------+
                    |
          Authenticated Callables
        (App Check + Firebase Auth)
                    |
             Cloud Functions
                    |
        +-----------+-----------+
        |           |           |
   Firebase Auth  Firestore   Gemini
                 (users/{uid})  (general questions)
```

---

## 7. Technology Stack

| Category | Technology |
|---|---|
| IDE | Android Studio |
| Language | Java |
| User Interface | Native XML |
| Build System | Gradle Kotlin DSL (AGP 8.7.3, Gradle 8.9 wrapper) |
| Authentication | Firebase Authentication (Email/Password) |
| Database | Cloud Firestore |
| Backend | Firebase Cloud Functions (Node.js 22) |
| App Integrity | Firebase App Check (debug provider / Play Integrity) |
| AI | Gemini (default model `gemini-2.5-flash`) |
| Local Testing | Firebase Emulator Suite |

### Android Configuration

| Setting | Value |
|---|---|
| Package | `com.kdss.portal` |
| Compile SDK | 35 |
| Gradle JDK | 17 |
| Java Compatibility | 11 |
| Firebase Project (`.firebaserc`) | `kdss-school-management` |

---

## 8. Android Studio Setup (Windows)

### Prerequisites

- Android Studio.
- Android SDK Platform 35 and Android SDK Build Tools.
- JDK 17 set under **Settings > Build, Execution, Deployment > Build Tools > Gradle > Gradle JDK**.

### Steps

1. Extract the archive into a new directory.
2. Open the `KDSS_Kahuta` folder (the directory containing `settings.gradle.kts`) in Android Studio.
3. Review `app/google-services.json`. It is the original Firebase Android client configuration, **not** a private service-account key. If you use an isolated staging project, replace it with that project's client config and select the matching project in Firebase CLI.
4. Register the Android app `com.kdss.portal` and its signing fingerprints in Firebase.
5. Sync Gradle.

### Build and Test

In the Android Studio terminal:

```powershell
.\gradlew.bat clean :app:assembleDebug :app:testDebugUnitTest
```

Run lint separately:

```powershell
.\gradlew.bat :app:lintDebug
```

**APK output location (after a successful build):**

```
app/build/outputs/apk/debug/app-debug.apk
```

Use Android Studio **Run** on a phone or emulator. No prebuilt APK is supplied because the available environment could not download Gradle or access the Android SDK.

---

## 9. Backend Testing with Firebase Emulator Suite

**Requirements:** Node.js 22, Java suitable for the Firebase emulators, Firebase CLI, and the Firebase Android client configuration for the selected project. All credentials must stay on your own machine.

### Start the Emulators

```powershell
cd functions
npm ci
npm test
cd ..
firebase emulators:start --only auth,firestore,functions
```

| Service | Port |
|---|---|
| Auth | 9099 |
| Firestore | 8080 |
| Functions | 5001 |

Use a fresh local dataset and never point seed scripts at live services.

### Seed Test Accounts

Leave the emulator terminal open. In a separate PowerShell window:

```powershell
$env:FIREBASE_AUTH_EMULATOR_HOST='127.0.0.1:9099'
$env:FIRESTORE_EMULATOR_HOST='127.0.0.1:8080'
$env:KDSS_SEED_PASSWORD=Read-Host 'Enter a temporary emulator-only password'
node functions\seed-emulator.js
Remove-Item Env:KDSS_SEED_PASSWORD
```

Use a temporary password of at least 12 characters and never share it. The seed script requires both exact emulator hosts and refuses to seed live Firebase.

| Portal | Campus ID |
|---|---|
| Student | `STU-101` |
| Teacher | `TCH-201` |
| Parent | `PARENT` |
| Administrator | `ADM-001` |

- The student is linked to `STU-101`, class `C10A`, subject `MATH10`.
- Teacher and parent relationships are seeded.
- The test admin has explicit finance permission.
- No attendance, marks, fees, messages, or official notices are invented. Enter test data through the portal forms.
- Use a fresh dataset if the emulator already holds these Campus IDs under different email addresses.

### Connect Android to the Emulators

Debug builds default to live Firebase unless `kdssEmulatorHost` is supplied.

**Android Studio emulator** — add to your local `gradle.properties`, then sync and rebuild:

```properties
kdssEmulatorHost=10.0.2.2
```

**Physical phone (USB debugging)** — use ADB reverse and set `kdssEmulatorHost=127.0.0.1`:

```powershell
adb reverse tcp:9099 tcp:9099
adb reverse tcp:8080 tcp:8080
adb reverse tcp:5001 tcp:5001
```

Alternatively build with `-PkdssEmulatorHost=10.0.2.2` (or the appropriate host). Remove the property to test the staging/live backend.

---

## 10. App Check and Gemini Configuration

### App Check

| Build | Provider | Action |
|---|---|---|
| Debug | Firebase debug provider | Register the token printed in Logcat under **App Check > Manage debug tokens** in the same project. Keep it private. |
| Release | Play Integrity | Register real signing fingerprints, configure the provider, and verify attestation on the intended distribution channel. |

App Check is deliberately enforced on every callable.

### Gemini

1. Create a private `functions/.secret.local` on your own computer:
   ```
   GEMINI_API_KEY=your_actual_key
   ```
2. Restart Functions.
3. Never commit or upload this file.

Record-backed questions (attendance, fee balances) are calculated on the server and do not need a Gemini request, although the callable's secret binding still needs emulator configuration.

`GEMINI_MODEL` defaults to `gemini-2.5-flash` and can be changed to an enabled compatible model in your private server configuration. Gemini access, quotas, and possible charges depend on your account/project.

---

## 11. Staging / Live Deployment

> **Warning:** Do not overwrite a school's existing database or deployed functions before backing them up and reviewing the migration. Use an isolated staging project first.

The Android client config, Auth users, and Firestore data must all belong to the **same** Firebase project.

### Steps

1. Enable **Email/Password Auth**, **Firestore**, and **App Check**. Set up Cloud Functions billing if Firebase requires it.
2. Obtain the Firebase web API key for server-side Identity Toolkit password verification (distinct from the Gemini key). Configure `AUTH_WEB_API_KEY` in a local, ignored `functions/.env.<project-id>` file. `GEMINI_MODEL` may also be set there.
3. Set the Gemini secret from your own terminal (the CLI prompts for the value):
   ```powershell
   firebase functions:secrets:set GEMINI_API_KEY --project <staging-project-id>
   ```
4. Run `npm ci` and `npm test` in `functions/`.
5. Deploy only after authorization:
   ```powershell
   firebase deploy --only functions,firestore:rules --project <staging-project-id>
   ```
6. Confirm App Check requests pass without weakening security.

### Backend Requirements

- The runtime account needs appropriate Firebase Admin/Auth and Firestore permissions, including the ability to mint custom tokens.
- Do **not** grant Android clients Admin SDK credentials.
- Direct Firestore reads/writes are intentionally denied; the app uses authenticated callable endpoints. This replaces the earlier mismatched direct-client design.

### Migrating Existing Users

Existing users must have a trusted Firestore `users/{firebaseUid}` document matching their Auth account, active role, and normalized Campus ID. Follow the migration checklist in `docs/DATA_MODEL.md`. The first admin must be established by an authorized Firebase operator.

---

## 12. User Workflow

| Role | Typical Workflow |
|---|---|
| Admin | Create classes and subjects → provision accounts or approve applications → link records using card IDs → publish marks |
| Teacher | Create assignments → mark attendance → enter marks (draft) → upload resource links → message linked parents |
| Student | View own records → submit assignment references → practice quiz → ask the School Assistant |
| Parent | View linked child data → submit leave requests → authorized communication → ask the School Assistant |

---

## 13. Testing and Verification

| Document | Purpose |
|---|---|
| `VERIFICATION.md` | Checks actually performed |
| `docs/REQUIREMENTS_STATUS.md` | Implemented source changes and remaining work |
| `docs/DATA_MODEL.md` | Central schema and migration checklist |
| `docs/DEVICE_TEST_PLAN.md` | Acceptance tests |

> Source-level implementation should not be confused with independently verified functionality. The current source is **not intended for real school data** until live integration, rule/permission, and device tests have passed.

---

## 14. Known Limitations

- Not a compiled APK, deployed backend, or certified production release.
- File attachments are not yet supported.
- Multi-image gallery uploads are not yet supported.
- School-specific syllabus and quiz content are not included.
- PDF challans are not implemented.
- Secure QR verification is not implemented.
- FCM push notifications are not implemented.
- Live transport tracking is not implemented.
- Migration of previous device-only records needs further work.
- Native record forms use manual record IDs and bounded lists rather than domain-specific selectors or full pagination.
- Live integration, rule/permission, and device tests are still outstanding.

---

## 15. Future Improvements

- [ ] Complete live integration and device acceptance tests.
- [ ] File attachments and multi-image gallery uploads.
- [ ] School-specific syllabus and quiz content.
- [ ] PDF challans and secure QR verification.
- [ ] Firebase Cloud Messaging (FCM) notifications.
- [ ] Live transport tracking.
- [ ] Migration tooling for previous device-only records.
- [ ] Domain-specific selectors and full pagination in record forms.

---

## 16. Contributing

Contributions, suggestions, and improvements are welcome.

1. Fork the repository.
2. Create a feature branch.
3. Implement your changes.
4. Run relevant tests (`npm test` in `functions/`, `:app:testDebugUnitTest` for Android).
5. Submit a Pull Request with a clear description.

```bash
git checkout -b feature/your-feature
```

Never commit credentials, `.secret.local`, `.env.*` files, or debug tokens. Preserve a backup of the old installation and source before upgrading.

---

## 17. License

No license has been specified for this project. Select and add a suitable license before granting permissions for reuse, modification, or redistribution.

---

**KDSS Kahuta 3.1**
*Secure School Management with a Personalized Assistant.*
