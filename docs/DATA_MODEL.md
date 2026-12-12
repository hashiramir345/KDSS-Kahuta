# Central data model and migration

All record reads/writes are callable functions, authenticated with Firebase Auth and enforced App Check. Roles are obtained from `users/{auth.uid}` on the server; the UI role is only a presentation hint. Direct Firestore client access is denied. Firebase Admin SDK ignores Firestore rules; the allowlists and target validation in `functions/access.js` and `functions/index.js` are the authority. No Firestore or Auth data was migrated during this development session.

## User identity

`users/{FirebaseUid}`: `campusId` (unique uppercase), `email` (same as Firebase Auth), `name`, `role` (`student`, `teacher`, `parent`, `admin`), `active` boolean. Role-specific trusted relationships:
- Student: `studentId` references `students/{id}`.
- Teacher: `classIds` and `subjectIds` arrays of record IDs. Each subject references its class.
- Parent: `linkedStudentIds` array. Each child must be explicitly linked; no matching by name or claimed client ID.
- Admin: optional `permissions` containing `finance` for fee/salary records. Only an authorized backend operator may establish admin privilege or finance permissions. No password field should appear in Firestore.

| Collection | Key and core fields |
|---|---|
| students | Student record ID; name, classId, rollNumber, status, active |
| teachers / parents | Campus ID; name, campusId, relationships in users |
| classes | Record ID; name, section |
| subjects | Record ID; name, classId |
| attendance | SHA-256 of studentId:date for new writes; studentId, classId, date YYYY-MM-DD, status present/absent/holiday |
| results | SHA-256 of studentId:subjectId:exam for new writes; studentId, classId, subjectId, exam, marks, maximum, published |
| assignments | classId, subjectId, title, description, dueDate |
| submissions | SHA-256 of studentId:assignmentId; studentId, classId, assignmentId, title, description, status |
| materials | classId, subjectId, title, description, approved HTTPS url (do not enter private public-link documents) |
| timetables / exams | classId, subjectId, title, day/time or date |
| fees | studentId, title, amount, paid, dueDate |
| salaries | title, amount, paid, date; finance permission only |
| library / transport | studentId, title, dueDate/status or description |
| leave | ownerUid, optional studentId, title, description, date, status |
| messages | studentId, classId, senderUid, recipientUid, description, date |
| notices / events / schoolPolicies | title, description, optional date / URL, published boolean |
| admissions / teacherApplications | name, email, phone, classId and role-specific fields, status, date; approval creates Auth and users record |
| staff | name, title, description |
| campusIds | Reservation of unique Campus IDs during account provisioning |
| auditLogs / archivedRecords | Admin actions and archive retained records; no credentials |
| users/{uid}/aiScopes/{scopeHash}/chats/{chatId}/messages | User/assistant messages; scope hash based on authorized relationships |
| aiUsage | UID and Pakistan calendar day; 30 attempted requests max |
| loginLimits / applicationLimits | Rate limits; hashed keys |

Records returned by the API are projected onto allowlisted fields; secrets and raw user documents are not returned. List views reject more than 200 matching rows rather than silently inventing totals; implement paginated indexed queries before large-scale production use. Class/subject deletion is blocked because it can orphan dependent records. Student status changes can deactivate access to the linked student record. Account disable/reactivation is separate.

## Safe migration sequence

1. Export/back up the existing Firebase project and save the original device/app/source. Do not copy any passwords or private service-account keys into this archive. Review whether a legacy secret was exposed and rotate it where applicable.
2. Inspect existing collection/field names with an authorized school operator. Confirm user Auth UID matches the document ID, email matches, and the Campus ID is unique and uppercase. Resolve duplicates before provisioning.
3. Create/verify actual classes and subject IDs. Map student documents and validate parent links and teacher assignments with school records. Do not infer relationships from names, email prefixes or unverified data. Existing students lacking `studentId` safely receive no private student records until linked.
4. Export and review legacy device-only records separately. Only verified records should be imported through trusted backend tools; the new UI no longer reads those stores. Existing local data was not automatically deleted or uploaded.
5. Normalize attendance and marks to the canonical document IDs shown above if moving old records. Review duplicate dates/exams. Review published status and fee balances. For a staging dataset, test each role and unauthorized request before any production rollout.
6. Old chat paths are not silently copied. The new `aiScopes` history uses role/relationship scoping; decide retention and migration with the school. Limit retained chat data and usage logs using an approved retention policy. General user-provided chat text may be processed by Gemini; do not enter unnecessary private data. Retrieved private school records are answered directly by the backend and are not included in model context.
7. Verify storage access and implement secure attachment rules before uploading real school files. The current material/gallery screen supports approved HTTPS links, not private file storage. FCM, fee PDFs, QR verification and live tracking require separate implementation.
8. On provisioning interruption, reconcile orphan Auth accounts and `campusIds` reservations using a trusted backend operator. Auth and Firestore are separate systems; best-effort compensation is not an atomic cross-service transaction. Backups, operational monitoring, retention and recovery must be established by the school before production.
