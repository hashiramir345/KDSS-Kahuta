/**
 * Seeds test accounts and initial data into the local Firebase emulators.
 */
"use strict";

const admin = require("firebase-admin");
const fs = require("node:fs");
const path = require("node:path");

const projectId = JSON.parse(
    fs.readFileSync(path.join(__dirname, "../.firebaserc"), "utf8")
).projects.default;

const password = process.env.KDSS_SEED_PASSWORD;

if (
    process.env.FIREBASE_AUTH_EMULATOR_HOST !== "127.0.0.1:9099" ||
    process.env.FIRESTORE_EMULATOR_HOST !== "127.0.0.1:8080" ||
    !password ||
    password.length < 12
) {
    console.error(
        "Use local Auth + Firestore emulators and set KDSS_SEED_PASSWORD (12+ characters). No live seeding allowed."
    );
    process.exit(1);
}

admin.initializeApp({ projectId });
const db = admin.firestore();

/**
 * Creates or resets the test student in the local Firebase emulators.
 */
async function createOrResetStudent() {
    await db.doc("classes/C10A").set({ name: "Grade 10", section: "A" });
    await db.doc("subjects/MATH10").set({ name: "Mathematics", classId: "C10A" });
    await db.doc("students/STU-101").set({
        name: "Evaluation Student",
        classId: "C10A",
        rollNumber: "101",
        status: "Current",
        active: true
    });
}

/**
 * Seeds all test accounts into the local Firebase emulators.
 */
async function seedAllAccounts() {
    await createOrResetStudent();

    const accounts = [
        { campusId: "STU-101", role: "student", name: "Evaluation Student", studentId: "STU-101" },
        { campusId: "TCH-201", role: "teacher", name: "Evaluation Teacher", classIds: ["C10A"], subjectIds: ["MATH10"] },
        { campusId: "PARENT", role: "parent", name: "Evaluation Parent", linkedStudentIds: ["STU-101"] },
        { campusId: "ADM-001", role: "admin", name: "Evaluation Administrator", permissions: ["finance"] }
    ];

    for (const a of accounts) {
        const email = a.campusId.toLowerCase() + "@example.test";
        const existing = await db.collection("users").where("campusId", "==", a.campusId).limit(2).get();
        if (existing.size > 1 || (existing.size === 1 && existing.docs[0].data().email !== email)) {
            throw new Error("Campus ID already exists in this emulator. Use a fresh isolated emulator dataset.");
        }
        let user;
        try {
            user = await admin.auth().getUserByEmail(email);
        } catch (e) {
            if (e.code !== "auth/user-not-found") throw e;
            user = await admin.auth().createUser({ email, password, displayName: a.name });
        }
        await admin.auth().updateUser(user.uid, { password, disabled: false });
        await db.doc(`users/${user.uid}`).set({ ...a, email, active: true }, { merge: true });
        await db.doc(`campusIds/${a.campusId}`).set({ uid: user.uid, status: "active" });
        console.log(`Ready: ${a.campusId} (${a.role})`);
    }

    console.log(
        "Local evaluation accounts created. School academic records are intentionally empty; enter test records through the admin/teacher portal."
    );
}

seedAllAccounts().catch((e) => {
    console.error("Seed failed:", e.code || e.message);
    process.exitCode = 1;
});
