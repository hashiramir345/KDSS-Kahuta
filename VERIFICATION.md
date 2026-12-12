# Verification report — KDSS 3.1

## Performed locally

- `node --test functions/test/*.test.js`: **53 passed, 0 failed** (47 pure policy/calculation tests and 6 callable-handler tests with an in-memory database adapter). Tests cover role boundaries, own/linked records, subject/class restrictions, finance permissions, guest publications, attendance key deduplication, conversation isolation, historical record withholding, request deduplication and 30-attempt quota. The mock adapter does not emulate all Firestore behaviors, transactions under concurrency, Firebase Auth or App Check.
- `node --check`: backend JavaScript syntax checked.
- Java 11 syntax parse using JDK compiler parser: 27 Java files; no syntax errors. This is not an Android typecheck/compile.
- XML parse / Java resource-reference inspection: 65 XML files parsed (includes manifests); no missing Java resource references detected.
- Java `PortalFeatures` / `PortalFeatureCheck`: 60 menu permission checks passed. This checks navigation visibility, not server authorization.
- Source archive hygiene: no node_modules, Gradle/build outputs, old APK, local.properties, local secret files or signing keystores. Original Firebase client config retained. No production writes performed.

## Not performed

- Android Gradle compilation or Android lint, APK generation or install. The wrapper was attempted but `services.gradle.org` could not resolve (`UnknownHostException`), and Android SDK is not installed here.
- Physical device visual checks, 16 KB APK alignment, actual gesture testing, instrumentation or UI testing.
- Firebase CLI deployment, real emulator/live Auth, App Check, Firestore security rule evaluation, real Gemini calls, account provisioning and concurrency under the real backend.
- Migration of existing records or production data, production backup/restore validation.

The backend tests use synthetic in-memory data; no real school records are supplied or assumed. Use the included device test plan and README before real use.
