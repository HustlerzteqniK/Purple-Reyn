const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_101";
const BOB_UID = "bob_uid_202";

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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("withdrawals").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "Hacker",
      email: "h@example.com",
      pointsBalance: 500,
      vipTier: "Free Explorer",
      totalWithdrawnUsd: 0,
      partnerClicksCount: 0,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner can create and update their own UserAccount; cross-user and ghost fields rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  // Valid create
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "Alice",
      email: "alice@example.com",
      pointsBalance: 500,
      vipTier: "Free Explorer",
      totalWithdrawnUsd: 0,
      partnerClicksCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject ghost field on update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      username: "Alice Pro",
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Valid partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      username: "Alice Rewards",
      pointsBalance: 12500,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user read & write rejected
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      username: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Withdrawals enforce $10 minimum for PayPal/BTC, allow Gift Cards >= $1, and reject id field or cross-user access", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 3000);

  // PayPal under $10.00 MUST fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("withdrawals").doc("wd_low").set({
      userId: ALICE_UID,
      amountUsd: 5.0,
      pointsDeducted: 5000,
      method: "PayPal",
      category: "Cash",
      destination: "alice@example.com",
      status: "Pending Review",
      referenceCode: "PR-1001",
      createdAt: now,
      updatedAt: now,
    })
  );

  // @DocumentId `id` field inside payload MUST fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("withdrawals").doc("wd_id").set({
      id: "wd_id",
      userId: ALICE_UID,
      amountUsd: 10.0,
      pointsDeducted: 10000,
      method: "PayPal",
      category: "Cash",
      destination: "alice@example.com",
      status: "Pending Review",
      referenceCode: "PR-1002",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid PayPal $10.00 withdrawal succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("withdrawals").doc("wd_ok").set({
      userId: ALICE_UID,
      amountUsd: 10.0,
      pointsDeducted: 10000,
      method: "PayPal",
      category: "Cash",
      destination: "alice@example.com",
      status: "Pending Review",
      referenceCode: "PR-1003",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid Gift Card $5.00 redemption succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("withdrawals").doc("wd_gift").set({
      userId: ALICE_UID,
      amountUsd: 5.0,
      pointsDeducted: 5000,
      method: "Amazon Digital Gift Card",
      category: "Gift Card",
      destination: "alice@example.com",
      status: "Pending Review",
      referenceCode: "PR-1004",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Owner list succeeds; cross-user list/read fails
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("withdrawals").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("withdrawals").get());
});

test("Partner activities & chat messages enforce ownership and valid payloads", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("partner_activities").doc("act_1").set({
      userId: ALICE_UID,
      platformName: "TimeBucks",
      platformUrl: "https://timebucks.com/",
      category: "Surveys",
      accountEmail: "evilletek@gmail.com",
      pointsAwarded: 50,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chat_messages").doc("msg_1").set({
      userId: ALICE_UID,
      senderRole: "user",
      text: "How do I withdraw via PayPal?",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("partner_activities").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("chat_messages").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("chat_messages").get());
});
