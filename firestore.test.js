const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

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

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

test("Unauthenticated user cannot read or write any user collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("watchlist").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("history").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Hacker",
      preferredCategory: "All",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("User profile create, partial update, and immutability checks", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastDate(10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      preferredCategory: "All",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredCategory: "Sci-Fi",
      updatedAt: pastDate(1000),
    })
  );

  // Reject mutating createdAt
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );

  // Reject extra ghost field (shadow update)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredCategory: "Horror",
      isAdmin: true,
      updatedAt: pastDate(500),
    })
  );

  // Reject listing root users collection
  await assertFails(aliceDb.collection("users").get());
});

test("Watchlist create, list, update, delete & cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(10000);

  const validPayload = {
    userId: ALICE_UID,
    movieId: "tears_of_steel",
    title: "Tears of Steel",
    subtitle: "Sci-Fi action short by Blender Institute",
    posterUrl: "https://archive.org/services/img/Tears-of-Steel",
    backdropUrl: "https://archive.org/services/img/Tears-of-Steel",
    streamUrl: "https://archive.org/download/Tears-of-Steel/tears_of_steel_720p.mp4",
    archiveIdentifier: "Tears-of-Steel",
    category: "Sci-Fi",
    year: 2012,
    durationLabel: "12m",
    sourceLabel: "Blender Open",
    createdAt: created,
    updatedAt: created,
  };

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("watchlist")
      .doc("tears_of_steel")
      .set(validPayload)
  );

  // List own watchlist succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("watchlist").get()
  );

  // Partial update succeeds
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("watchlist")
      .doc("tears_of_steel")
      .update({
        durationLabel: "12m 14s",
        updatedAt: pastDate(1000),
      })
  );

  // Reject @DocumentId "id" field on fresh create
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("watchlist")
      .doc("sintel")
      .set({
        ...validPayload,
        id: "sintel",
        movieId: "sintel",
        title: "Sintel",
      })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("watchlist")
      .doc("big_buck_bunny")
      .set({
        ...validPayload,
        movieId: "big_buck_bunny",
        createdAt: new Date(Date.now() + 60000),
        updatedAt: new Date(Date.now() + 60000),
      })
  );

  // Bob cannot read, list, update, or delete Alice's watchlist
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("watchlist")
      .doc("tears_of_steel")
      .get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("watchlist").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("watchlist")
      .doc("tears_of_steel")
      .delete()
  );

  // Alice can delete her own item
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("watchlist")
      .doc("tears_of_steel")
      .delete()
  );
});

test("Watch history progress create, update, list & bounds checks", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(10000);

  const historyPayload = {
    userId: ALICE_UID,
    movieId: "sintel",
    title: "Sintel",
    posterUrl: "https://archive.org/services/img/Sintel",
    backdropUrl: "https://archive.org/services/img/Sintel",
    streamUrl: "https://archive.org/download/Sintel/sintel-2048-stereo.mp4",
    archiveIdentifier: "Sintel",
    category: "Fantasy",
    year: 2010,
    durationLabel: "14m",
    sourceLabel: "Blender Open",
    positionMs: 120000,
    durationMs: 888000,
    createdAt: created,
    updatedAt: created,
  };

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("history")
      .doc("sintel")
      .set(historyPayload)
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("history").get()
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("history")
      .doc("sintel")
      .update({
        positionMs: 240000,
        durationMs: 888000,
        updatedAt: pastDate(1000),
      })
  );

  // Reject negative position
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("history")
      .doc("sintel")
      .update({
        positionMs: -100,
        updatedAt: pastDate(500),
      })
  );

  // Reject cross-user write
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("history")
      .doc("sintel")
      .update({
        positionMs: 500000,
        updatedAt: pastDate(500),
      })
  );
});
