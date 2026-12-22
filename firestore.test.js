const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_yaqeen";
const BOB_UID = "bob_yaqeen";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

function baseProfile(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    displayName: "أحمد",
    activeTheme: "emerald",
    points: 100,
    totalRoundsPlayed: 0,
    loginStreak: 1,
    lastLoginDate: "2026-12-22",
    lastListenReciterId: "mishary",
    lastListenSurahId: 1,
    lastListenPositionMs: 0,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

test("Unauthenticated users are denied all access", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("users").doc(ALICE_UID).set(baseProfile(ALICE_UID)));
});

test("Owner can create profile with 100 welcome points; forged points fail", async () => {
  const db = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(db.collection("users").doc(ALICE_UID).set(baseProfile(ALICE_UID)));
  await assertFails(
    db.collection("users").doc(BOB_UID).set(baseProfile(BOB_UID))
  );
  await testEnv.clearFirestore();
  await assertFails(
    db.collection("users").doc(ALICE_UID).set(baseProfile(ALICE_UID, { points: 9999 }))
  );
});

test("Cross-user isolation blocks Bob from reading or updating Alice", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(baseProfile(ALICE_UID)));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "مخترق",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Profile update cannot mutate points directly; reward update enforces bounds", async () => {
  const db = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(db.collection("users").doc(ALICE_UID).set(baseProfile(ALICE_UID)));
  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).update({
      displayName: "أحمد محمد",
      bio: "محب للقرآن",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    db.collection("users").doc(ALICE_UID).update({
      displayName: "أحمد",
      points: 500,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).update({
      points: 210,
      totalRoundsPlayed: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    db.collection("users").doc(ALICE_UID).update({
      points: 5000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Subcollections allow owner CRUD and safe list queries on empty collections", async () => {
  const db = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);
  await assertSucceeds(db.collection("users").doc(ALICE_UID).collection("favorites").get());
  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).collection("favorites").doc("fav_1").set({
      userId: ALICE_UID,
      itemType: "surah",
      itemId: "mishary_1",
      title: "سورة الفاتحة",
      createdAt: now,
    })
  );
  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).collection("unlockedItems").doc("royal_gold").set({
      userId: ALICE_UID,
      storeItemId: "royal_gold",
      category: "themes",
      cost: 1100,
      createdAt: now,
    })
  );
  await assertFails(
    db.collection("users").doc(ALICE_UID).collection("unlockedItems").doc("royal_gold").update({
      cost: 0,
    })
  );
  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).collection("prayerLogs").doc("log_1").set({
      userId: ALICE_UID,
      dateKey: "2026-12-22",
      prayerName: "fajr",
      oathRecorded: true,
      oathDurationSec: 5,
      createdAt: now,
    })
  );
  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).collection("backups").doc("bk_1").set({
      userId: ALICE_UID,
      displayName: "أحمد",
      lastListenReciterId: "mishary",
      lastListenSurahId: 1,
      lastListenPositionMs: 12000,
      favoriteIds: ["mishary_1"],
      savedSituationIds: ["sit_0"],
      createdAt: now,
    })
  );
  await assertFails(
    db.collection("users").doc(ALICE_UID).collection("backups").doc("bk_bad").set({
      userId: ALICE_UID,
      displayName: "أحمد",
      lastListenReciterId: "mishary",
      lastListenSurahId: 1,
      lastListenPositionMs: 0,
      favoriteIds: [],
      savedSituationIds: [],
      points: 99999,
      createdAt: now,
    })
  );
});
