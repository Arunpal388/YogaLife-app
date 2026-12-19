const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_yoga_123";
const BOB_UID = "bob_yoga_456";
const ADMIN_UID = "admin_yoga_789";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

function validProfilePayload(uid, ts) {
  return {
    userId: uid,
    displayName: "Ananya Sharma",
    email: "ananya@example.com",
    experienceLevel: "BEGINNER",
    dailyMinutesGoal: 20,
    preferredTime: "MORNING",
    wellnessGoals: ["Flexibility", "Stress Relief"],
    preferredLanguage: "en",
    onboardingCompleted: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, now))
  );
  await assertFails(
    unauthDb.collection("managedContent").where("published", "==", true).get()
  );
});

test("User profile: owner create, partial update, cross-user denial, ghost field & future timestamp rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Partial update preserves createdAt and userId
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      experienceLevel: "INTERMEDIATE",
      preferredLanguage: "hi",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field / privilege escalation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "admin",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject tampered future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      dailyMinutesGoal: 30,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user PII read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject @DocumentId 'id' inside payload
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      ...validProfilePayload(BOB_UID, created),
      id: BOB_UID,
    })
  );
});

test("User subcollections (progress, favorites, challengeProgress, reminders): owner CRUD & isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  // Progress log
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("progress").doc("log_1").set({
      userId: ALICE_UID,
      itemId: "session_morning_sun",
      itemTitle: "Morning Sun Salutation",
      itemType: "YOGA",
      durationMinutes: 15,
      dateKey: "2026-12-18",
      createdAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("progress").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("progress").get()
  );

  // Favorites
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("favorites").doc("fav_tadasana").set({
      userId: ALICE_UID,
      itemId: "asana_tadasana",
      itemType: "ASANA",
      title: "Tadasana",
      createdAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("favorites").get()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("favorites").doc("fav_tadasana").delete()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("favorites").get()
  );

  // Challenge Progress
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("challengeProgress").doc("plan_7day").set({
      userId: ALICE_UID,
      challengeId: "plan_7day",
      completedDays: [1],
      currentDay: 2,
      completed: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("challengeProgress").doc("plan_7day").update({
      completedDays: [1, 2],
      currentDay: 3,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("challengeProgress").doc("plan_7day").get()
  );

  // Reminders
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reminders").doc("rem_morning").set({
      userId: ALICE_UID,
      title: "Morning Yoga",
      reminderType: "YOGA",
      hour: 7,
      minute: 0,
      enabled: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reminders").doc("rem_morning").update({
      enabled: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("reminders").get()
  );
});

test("ManagedContent: verified admin can create/update/publish/delete; non-admin & spoofed email blocked; regular users can only list published", async () => {
  const verifiedAdminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: "palarun194811@gmail.com",
      email_verified: true,
    })
    .firestore();
  const spoofedAdminDb = testEnv
    .authenticatedContext("spoof_uid", {
      email: "palarun194811@gmail.com",
      email_verified: false,
    })
    .firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  const validContent = {
    contentType: "YOGA_SESSION",
    title: "Evening Wind Down",
    subtitle: "Gentle stretches for calm rest",
    category: "Evening Yoga",
    difficulty: "BEGINNER",
    durationMinutes: 15,
    description: "Release daily tension with slow breathing and seated postures.",
    steps: ["Start in Sukhasana", "Gentle seated twist", "Rest in Shavasana"],
    benefits: ["Calms the nervous system", "Improves sleep readiness"],
    precautions: ["Move gently without forcing stretches"],
    published: true,
    authorId: ADMIN_UID,
    createdAt: ts,
    updatedAt: ts,
  };

  // Non-admin and unverified email spoof denied
  await assertFails(
    aliceDb.collection("managedContent").doc("c_1").set({ ...validContent, authorId: ALICE_UID })
  );
  await assertFails(
    spoofedAdminDb.collection("managedContent").doc("c_1").set({ ...validContent, authorId: "spoof_uid" })
  );

  // Verified admin succeeds
  await assertSucceeds(
    verifiedAdminDb.collection("managedContent").doc("c_1").set(validContent)
  );
  await assertSucceeds(
    verifiedAdminDb.collection("managedContent").doc("c_1").update({
      published: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Unpublished doc blocked for regular user, allowed for admin
  await assertFails(aliceDb.collection("managedContent").doc("c_1").get());
  await assertSucceeds(verifiedAdminDb.collection("managedContent").doc("c_1").get());

  // Re-publish so user query succeeds
  await assertSucceeds(
    verifiedAdminDb.collection("managedContent").doc("c_1").update({
      published: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Regular user filtered query succeeds; unfiltered query fails
  await assertSucceeds(
    aliceDb.collection("managedContent").where("published", "==", true).get()
  );
  await assertFails(aliceDb.collection("managedContent").get());

  // Admin can list all and delete
  await assertSucceeds(verifiedAdminDb.collection("managedContent").get());
  await assertSucceeds(verifiedAdminDb.collection("managedContent").doc("c_1").delete());
});
