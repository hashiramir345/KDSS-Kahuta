// KDSS demo accounts: creates 4 Auth users and their Firestore profiles.
const admin = require("firebase-admin");
const path = require("path");
const fs = require("fs");

let keyPath = path.join(__dirname, "serviceAccountKey.json");
if (!fs.existsSync(keyPath)) {
  const rootKeyPath = path.join(__dirname, "..", "serviceAccountKey.json");
  if (fs.existsSync(rootKeyPath)) {
    keyPath = rootKeyPath;
  }
}

const key = require(keyPath);

admin.initializeApp({ credential: admin.credential.cert(key) });
const db = admin.firestore();

const accounts = [
  { campusId: "STU-101", role: "student", name: "Test Student", password: "student123", studentId: "STU-101" },
  { campusId: "TCH-201", role: "teacher", name: "Test Teacher", password: "teacher123" },
  { campusId: "PARENT", role: "parent", name: "Test Parent", password: "parent123", linkedStudentIds: ["STU-101"] },
  { campusId: "ADM-001", role: "admin", name: "Test Admin", password: "admin123" },
];

async function main() {
  for (const { password, ...profile } of accounts) {
    const email = profile.campusId.toLowerCase() + "@example.test";
    let user;
    try {
      user = await admin.auth().getUserByEmail(email);
      await admin.auth().updateUser(user.uid, { password, disabled: false });
    } catch (e) {
      if (e.code !== "auth/user-not-found") throw e;
      user = await admin.auth().createUser({ email, password, displayName: profile.name });
    }
    await db.doc("users/" + user.uid).set({ ...profile, email, active: true }, { merge: true });
    await db.doc("campusIds/" + profile.campusId).set({ uid: user.uid, status: "active" }, { merge: true });
    console.log("Ready:", profile.campusId);
  }
}

main().then(() => process.exit(0)).catch((e) => {
  console.error("Error:", e.message);
  process.exit(1);
});
