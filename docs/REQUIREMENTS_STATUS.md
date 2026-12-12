# V3.1 requirements and implementation report

Source basis: latest user-provided KDSS V3 ZIP plus `Original_AI_Chatbot_Guide.docx`; prior requirements and UI reference assets are retained in the project. This version is a substantial source implementation, **not** a complete verified production deployment. "Implemented" means code has been written; runtime verification is separate.

| Audit area | File(s) changed / approach | Status |
|---|---|---|
| Project configuration | Gradle 8.9 wrapper, AGP 8.7.3 retained, remove Java 25 daemon config, Node 22, ignore caches/secrets | Implemented; build pending |
| Firebase modes | `KDSSApplication`, variant `AppCheckManager` classes, debug manifest, configurable emulator host | Implemented; token registration / live test pending |
| Campus ID login | `LoginActivity`, `loginWithCampusId`: server API key, trusted role, Auth token UID comparison, bounded attempts, sanitized messages | Implemented; actual login pending |
| Session identity | `SessionManager`, startup sign-out of incompatible session, UID/Campus ID separated | Implemented; device test pending |
| Central storage | `SchoolApi`, `SchoolRecordsActivity`, `functions/access.js` and callable functions; scoped records, server write validation, deny-direct rules | Implemented; no live data migration or Firebase rule simulator tests |
| Admin provisioning | `kdssProvision`, `kdssRejectApplication`, `kdssAccounts`, `kdssUpdateAccount`, student/teacher/parent forms | Implemented; real Auth creation and recovery need staging tests |
| Student & parent | Role/linked-child queries, actual attendance ring/calendar, results, fees, subject/class linkage, assignment/submission and profile views | Implemented via generic forms; school data and device testing pending |
| Teacher | Assigned-class/subject checks, attendance, marks drafts, assignments, resources, linked parent messages | Implemented via generic forms; actual workflow tests pending |
| Admin record management | Classes, subjects, students, fees/salaries (explicit finance), exams/results, schedules, library, transport records, staff, notices, events, audit, leave reviews, reports | Implemented basic server-backed forms; financial accounting, fee receipts/PDF, library circulation workflow, detailed reporting, timetable conflicts and approval policies are incomplete |
| Global search | Module suggestions + server authorized record search, per-account local search history, manual category opening | Implemented; bounded queries, not full indexed/fuzzy search |
| UI and navigation | Preserve header, dashboard grid, logo, theme, bottom tabs on portal shell, back/scroll, circular attendance; real loading/error states | Implemented; visual parity/device gestures not verified; reusable record screen replaces some old specialized views |
| AI server | `kdssChat`: role & relationship checked; deterministic record answers; approved public policies/notices and recent general history for Gemini; no private school records sent to model; server secret; 30 attempts/day transaction; request IDs | Implemented; live Gemini and transaction concurrency not tested |
| AI Android | `AiChatActivity`, `AiChatManager`, `activity_ai_chat.xml`: role dashboard launch, conversation ID, history, new chat, responsive chat bubbles, busy/error state | Implemented; device testing pending |
| Voice | Runtime RECORD_AUDIO permission, speech availability, review before sending, cleanup | Implemented speech-to-text only; device testing pending |
| Account permissions | Role matrix, account links and finance access checked server-side; direct client reads denied | Policy and mocked callable tests passed; actual security-rules/emulator tests pending |
| Analysis | `kdssInsights` computes attendance and low-score flags from authorized records | Basic rule-based screening (not a trained predictive model) |
| Secure audit | Backend audit entries for record writes/archive/provisioning/account decisions | Basic implementation; production retention/monitoring not configured |
| School website | Existing `WebsiteActivity` and school website links preserved | Source preserved; connectivity unverified |
| Quiz | Original local science practice question/timer UI retained | Practice-only; verified school question bank / scoring sync pending |
| Attachments/gallery | Approved HTTPS resource and event links | Multi-photo uploads, gallery photo viewer, private PDF/assignment file storage not implemented; previous local-only gallery upload replaced by link workflow |
| Directory | Server-backed student records, status field and search | Dedicated present/alumni swipeable tabs not retained in generic record screen; restore during UI acceptance |
| Public admissions | Server submission, reference ID, admin review and account approval | Implemented; public status lookup and notification delivery pending |
| Advanced functions | School transport record listing and student identity record | Live vehicle tracking, QR digital ID verification, fee challan PDF, push notifications not implemented |
| Admin settings | Account relationship/activation controls, approved school-policy management | Full school-wide configuration and role editor not implemented; admin/finance grants operator-only |
| Testing | Node policy + mocked callable tests, Java parsing, XML parsing, local menu checks | Static/unit checks passed; Android compile, device tests, real Firebase and Gemini pending |

## Security choices and limitations

- No blanket Firestore allow rules; use callable APIs exclusively. Do not treat pure unit tests as proof of production security. Query pagination, stronger record validation across concurrent relationship changes, school-specific financial permissions, and explicit retention policies require further review.
- Passwords are passed to Firebase Auth/Identity Toolkit and not stored in Firestore, logs or source. Original seed scripts containing evaluation passwords and plaintext local approval implementation were retired. New local seed requires a user-supplied temporary password. Original app client configuration retained, private local secret omitted.
- Server chat scopes use UID and authorization relationships; historical private responses are withheld if the current record answer differs. General questions/history are sent to Gemini, so avoid entering personal details. Record questions use simple topic matching and bounded output; natural-language intent recognition and multi-topic/date-specific filtering are not comprehensive. Assistant does not make high-impact academic decisions.
- Production data not read, changed, seeded or deployed. No actual login or live API calls were made. Source ZIP excludes build outputs, caches, node_modules, private secret files and old APK.
