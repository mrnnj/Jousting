const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE = "alice_knight_1";
const BOB = "bob_knight_2";
const EVE = "eve_intruder_3";

const [host, portStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const port = parseInt(portStr, 10);

function pastTime(msAgo = 5000) {
  return new Date(Date.now() - msAgo);
}

function futureTime(msAhead = 60000) {
  return new Date(Date.now() + msAhead);
}

function validUserPayload(uid) {
  const now = pastTime();
  return {
    userId: uid,
    knightName: "Sir Aldric",
    heraldryId: "crimson",
    shieldPattern: "quartered",
    motto: "Honor Above All",
    traitId: "iron_will",
    wins: 2,
    losses: 1,
    draws: 0,
    joustsPlayed: 3,
    unhorsings: 1,
    brokenLances: 4,
    currentStreak: 2,
    bestStreak: 2,
    lungeCount: 4,
    shieldCount: 3,
    counterCount: 2,
    tournamentsWon: 0,
    renown: 240,
    activeTitle: "Sworn Squire",
    createdAt: now,
    updatedAt: now,
  };
}

function validLeaderboardPayload(uid) {
  const now = pastTime();
  return {
    userId: uid,
    knightName: "Sir Aldric",
    heraldryId: "crimson",
    shieldPattern: "quartered",
    activeTitle: "Sworn Squire",
    wins: 2,
    joustsPlayed: 3,
    unhorsings: 1,
    brokenLances: 4,
    tournamentsWon: 0,
    renown: 240,
    publicEntry: true,
    createdAt: now,
    updatedAt: now,
  };
}

function validDuelPayload(hostUid) {
  const now = pastTime();
  return {
    joinCode: "JOUST7",
    hostUid,
    hostName: "Sir Aldric",
    hostHeraldry: "crimson",
    hostPattern: "stripe",
    memberUids: [hostUid],
    status: "WAITING",
    runNumber: 1,
    maxRuns: 3,
    scoreA: 0,
    scoreB: 0,
    posA: 0,
    posB: 0,
    bruisesA: 0,
    bruisesB: 0,
    brokenA: 0,
    brokenB: 0,
    failuresA: 0,
    failuresB: 0,
    lastNote: "Awaiting challenger...",
    createdAt: now,
    updatedAt: now,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: { rules, host, port },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users are denied all collections", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE).get());
  await assertFails(db.collection("users").doc(ALICE).set(validUserPayload(ALICE)));
  await assertFails(db.collection("leaderboard").where("publicEntry", "==", true).get());
  await assertFails(db.collection("duels").where("status", "==", "WAITING").get());
});

test("User profile: owner create, partial update, cross-user denied, shadow field denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const bobDb = testEnv.authenticatedContext(BOB).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE).set(validUserPayload(ALICE)));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).update({
      knightName: "Dame Clara",
      renown: 300,
      updatedAt: pastTime(1000),
    })
  );

  // Cross-user read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE).get());
  await assertFails(bobDb.collection("users").doc(ALICE).update({ wins: 999, updatedAt: pastTime(1000) }));

  // Ghost/shadow field denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE).update({
      isAdmin: true,
      updatedAt: pastTime(1000),
    })
  );

  // Future timestamp denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE).update({
      renown: 310,
      updatedAt: futureTime(),
    })
  );

  // Immutable createdAt mutation denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE).update({
      createdAt: pastTime(100),
      updatedAt: pastTime(100),
    })
  );
});

test("Match history subcollection strictly isolated to owner", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const bobDb = testEnv.authenticatedContext(BOB).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).collection("matches").doc("m1").set({
      opponentName: "Sir Roland",
      opponentHeraldry: "sapphire",
      mode: "VS_AI",
      outcome: "WIN",
      playerScore: 8,
      opponentScore: 5,
      brokenLances: 2,
      reason: "Points",
      createdAt: pastTime(),
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE).collection("matches").get());
  await assertFails(bobDb.collection("users").doc(ALICE).collection("matches").get());
  await assertFails(
    aliceDb.collection("users").doc(ALICE).collection("matches").doc("m2").set({
      id: "m2", // forbidden @DocumentId field
      opponentName: "Sir Roland",
      opponentHeraldry: "sapphire",
      mode: "VS_AI",
      outcome: "WIN",
      playerScore: 8,
      opponentScore: 5,
      brokenLances: 2,
      reason: "Points",
      createdAt: pastTime(),
    })
  );
});

test("Leaderboard: signed-in filtered list succeeds, unfiltered fails, owner-only writes", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const bobDb = testEnv.authenticatedContext(BOB).firestore();

  await assertSucceeds(aliceDb.collection("leaderboard").doc(ALICE).set(validLeaderboardPayload(ALICE)));
  await assertSucceeds(bobDb.collection("leaderboard").where("publicEntry", "==", true).get());
  await assertFails(bobDb.collection("leaderboard").get()); // unfiltered fails
  await assertFails(bobDb.collection("leaderboard").doc(ALICE).update({ renown: 99999, updatedAt: pastTime(500) }));
});

test("Online Duels: host creates, guest joins, tactics set, host advances, terminal state locks", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const bobDb = testEnv.authenticatedContext(BOB).firestore();
  const eveDb = testEnv.authenticatedContext(EVE).firestore();

  await assertSucceeds(aliceDb.collection("duels").doc("duel_1").set(validDuelPayload(ALICE)));
  await assertSucceeds(bobDb.collection("duels").where("status", "==", "WAITING").get());

  // Host cannot join their own duel
  await assertFails(
    aliceDb.collection("duels").doc("duel_1").update({
      guestUid: ALICE,
      guestName: "Self",
      guestHeraldry: "gold",
      guestPattern: "cross",
      memberUids: [ALICE, ALICE],
      status: "SELECT_TACTICS",
      lastNote: "Bad join",
      updatedAt: pastTime(1000),
    })
  );

  // Guest joins validly
  await assertSucceeds(
    bobDb.collection("duels").doc("duel_1").update({
      guestUid: BOB,
      guestName: "Sir Roland",
      guestHeraldry: "sapphire",
      guestPattern: "cross",
      memberUids: [ALICE, BOB],
      status: "SELECT_TACTICS",
      lastNote: "Sir Roland enters the lists!",
      updatedAt: pastTime(1000),
    })
  );

  // Intruder cannot read active duel or submit tactics
  await assertFails(eveDb.collection("duels").doc("duel_1").get());
  await assertFails(
    eveDb.collection("duels").doc("duel_1").update({
      guestTactic: "LUNGE",
      updatedAt: pastTime(800),
    })
  );

  // Each member submits only their own tactic
  await assertSucceeds(
    aliceDb.collection("duels").doc("duel_1").update({
      hostTactic: "SHIELD",
      updatedAt: pastTime(700),
    })
  );
  await assertSucceeds(
    bobDb.collection("duels").doc("duel_1").update({
      guestTactic: "LUNGE",
      updatedAt: pastTime(600),
    })
  );

  // Cross-tactic tamper rejected
  await assertFails(
    bobDb.collection("duels").doc("duel_1").update({
      hostTactic: "COUNTER",
      updatedAt: pastTime(500),
    })
  );

  // Host finishes duel validly
  await assertSucceeds(
    aliceDb.collection("duels").doc("duel_1").update({
      status: "FINISHED",
      scoreA: 6,
      scoreB: 2,
      posA: 14,
      posB: 10,
      hostTactic: "",
      guestTactic: "",
      winnerUid: ALICE,
      lastNote: "Sir Aldric wins!",
      updatedAt: pastTime(400),
    })
  );

  // Terminal state lock rejects any further updates
  await assertFails(
    aliceDb.collection("duels").doc("duel_1").update({
      scoreA: 10,
      updatedAt: pastTime(200),
    })
  );
});
