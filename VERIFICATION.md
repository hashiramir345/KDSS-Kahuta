# Verification Report: KDSS Kahuta 3.1

![Backend Tests](https://img.shields.io/badge/Backend%20Tests-53%20passed-brightgreen)
![Failed](https://img.shields.io/badge/Failed-0-brightgreen)
![Android Build](https://img.shields.io/badge/Android%20Build-Not%20Verified-orange)
![Device Testing](https://img.shields.io/badge/Device%20Testing-Not%20Performed-orange)

This report lists the checks that were actually performed on this source archive, and those that were not.

> **Summary:** Backend logic and source structure were checked locally. Android compilation, device testing, and live Firebase integration are still outstanding.

---

## 1. Performed Locally

| Check | Result | Details |
|---|---|---|
| `node --test functions/test/*.test.js` | 53 passed, 0 failed | 47 pure policy/calculation tests and 6 callable-handler tests using an in-memory database adapter |
| `node --check` | Passed | Backend JavaScript syntax checked |
| Java 11 syntax parse | No errors | 27 Java files parsed with the JDK compiler parser |
| XML parse / resource-reference inspection | No errors | 65 XML files parsed (includes manifests); no missing Java resource references detected |
| `PortalFeatures` / `PortalFeatureCheck` | 60 checks passed | Menu permission checks (navigation visibility only) |
| Source archive hygiene | Clean | See below |

### 1.1 Backend Test Coverage

- Role boundaries
- Own and linked records
- Subject and class restrictions
- Finance permissions
- Guest publications
- Attendance key deduplication
- Conversation isolation
- Historical record withholding
- Request deduplication
- 30-attempt quota

> **Limitation:** The mock adapter does not emulate all Firestore behaviours, transactions under concurrency, Firebase Auth, or App Check.

### 1.2 Important Clarifications

- The Java syntax parse is **not** an Android typecheck or compile.
- The 60 `PortalFeatures` checks verify **navigation visibility**, not server authorization.

### 1.3 Source Archive Hygiene

| Item | Status |
|---|---|
| `node_modules` | Not present |
| Gradle / build outputs | Not present |
| Old APK | Not present |
| `local.properties` | Not present |
| Local secret files | Not present |
| Signing keystores | Not present |
| Original Firebase client config | Retained |
| Production writes | None performed |

---

## 2. Not Performed

| Area | Not Performed | Reason / Note |
|---|---|---|
| Android build | Gradle compilation, Android lint, APK generation, install | Wrapper attempted, but `services.gradle.org` could not resolve (`UnknownHostException`); Android SDK is not installed in the environment |
| Device testing | Physical device visual checks, 16 KB APK alignment, gesture testing, instrumentation and UI testing | No device or build available |
| Firebase integration | CLI deployment, real emulator / live Auth, App Check, Firestore security rule evaluation, real Gemini calls, account provisioning, concurrency under the real backend | Requires your Firebase setup |
| Migration | Migration of existing records or production data, production backup/restore validation | Requires real installation data |

---

## 3. Overall Status

| Area | Status |
|---|---|
| Backend policy and calculation logic | Verified locally (synthetic data) |
| Java and XML source structure | Syntax and reference checks passed |
| Android build and APK | Not verified |
| Device behaviour | Not verified |
| Live Firebase, App Check, Gemini | Not verified |
| Production data migration | Not verified |

---

## 4. Data Note

The backend tests use **synthetic in-memory data**. No real school records are supplied or assumed.

Before real use, follow the included device test plan (`docs/DEVICE_TEST_PLAN.md`) and the README.
