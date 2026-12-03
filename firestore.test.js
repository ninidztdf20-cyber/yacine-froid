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
const ADMIN_UID = "admin_yacine";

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

test("Unauthenticated user cannot read or write orders, users, or reviews", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("orders").where("userId", "==", ALICE_UID).get());
  await assertFails(unauth.collection("reviews").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
});

test("Customer can create own profile, register devices, and is blocked from setting vipMember=true", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      referralCode: "YACINE-ALICE",
      loyaltyPoints: 0,
      streakDays: 1,
      vipMember: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      referralCode: "YACINE-ALICE",
      loyaltyPoints: 0,
      streakDays: 1,
      vipMember: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("devices").doc("dev_1").set({
      userId: ALICE_UID,
      deviceType: "مكيف هواء",
      brand: "LG",
      purchaseYear: 2023,
      maintenanceIntervalMonths: 6,
      annualPlanActive: false,
      annualVisitsRemaining: 0,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Orders isolation: owner can create, update allowed fields, query own orders, and cannot read Bob's order", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "ninidztdf20@gmail.com",
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 2000);

  const validOrder = {
    orderNumber: "YLP-4521",
    userId: ALICE_UID,
    customerName: "أمينة",
    customerPhone: "0669123456",
    wilaya: "تندوف",
    commune: "حي القصابي",
    deviceType: "مكيف هواء",
    brand: "LG",
    faultTitle: "ضعف التبريد",
    scheduledDate: "2026-12-05",
    timeSlot: "09:00",
    urgency: "normal",
    discountPercent: 10,
    estimatedMinDzd: 1500,
    estimatedMaxDzd: 3500,
    finalPriceDzd: 0,
    status: "pending",
    paid: false,
    createdAt: now,
    updatedAt: now,
  };

  await assertSucceeds(aliceDb.collection("orders").doc("ord_1").set(validOrder));
  await assertSucceeds(aliceDb.collection("orders").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("orders").get()); // unfiltered list fails
  await assertFails(bobDb.collection("orders").doc("ord_1").get());
  await assertFails(bobDb.collection("orders").doc("ord_1").update({ customerNotes: "hijack", updatedAt: new Date(Date.now() - 500) }));

  // Customer cannot self-mark order as paid or done
  await assertFails(
    aliceDb.collection("orders").doc("ord_1").update({ status: "done", updatedAt: new Date(Date.now() - 500) })
  );

  // Customer can reschedule or add notes
  await assertSucceeds(
    aliceDb.collection("orders").doc("ord_1").update({
      customerNotes: "الباب الأزرق",
      scheduledDate: "2026-12-06",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Customer can send chat message on own order
  await assertSucceeds(
    aliceDb.collection("orders").doc("ord_1").collection("messages").doc("msg_1").set({
      orderOwnerUid: ALICE_UID,
      senderUid: ALICE_UID,
      senderName: "أمينة",
      senderRole: "customer",
      text: "متى يصل الفني؟",
      createdAt: new Date(Date.now() - 400),
    })
  );
  await assertFails(bobDb.collection("orders").doc("ord_1").collection("messages").where("orderOwnerUid", "==", ALICE_UID).get());

  // Admin can update status to done & manage inventory
  await assertSucceeds(
    adminDb.collection("orders").doc("ord_1").update({
      status: "done",
      finalPriceDzd: 2500,
      paid: true,
      completedAt: new Date(Date.now() - 200),
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertSucceeds(
    adminDb.collection("inventory").doc("part_1").set({
      name: "مكثف مكيف 45uF",
      category: "مكيفات",
      quantity: 8,
      minAlertQty: 2,
      buyPriceDzd: 600,
      sellPriceDzd: 1200,
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertFails(aliceDb.collection("inventory").get());
});
