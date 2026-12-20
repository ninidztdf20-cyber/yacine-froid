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
const TECH1_UID = "tech_001";
const TECH2_UID = "tech_002";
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

function adminCtx() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: "ninidztdf20@gmail.com",
    email_verified: true,
  }).firestore();
}

test("Unauthenticated user cannot read or write orders, users, technicians, slots, or reviews", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("orders").where("userId", "==", ALICE_UID).get());
  await assertFails(unauth.collection("reviews").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("technicians").get());
  await assertFails(unauth.collection("booked_slots").get());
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

test("Technicians CRUD is admin-only; self-update restricted to available flag only", async () => {
  const adminDb = adminCtx();
  const tech1Db = testEnv.authenticatedContext(TECH1_UID).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  const techDoc = {
    userId: TECH1_UID,
    displayName: "كريم",
    phone: "0669000001",
    specialties: ["ثلاجات", "مكيفات"],
    bio: "فني تبريد معتمد",
    experienceYears: 6,
    completedCount: 40,
    available: false,
    availabilityVerified: false,
    createdAt: now,
    updatedAt: now,
  };

  // Customer & tech cannot create technician profile
  await assertFails(aliceDb.collection("technicians").doc(TECH1_UID).set(techDoc));
  await assertFails(tech1Db.collection("technicians").doc(TECH1_UID).set(techDoc));

  // Admin can create and verify technician
  await assertSucceeds(adminDb.collection("technicians").doc(TECH1_UID).set(techDoc));
  await assertSucceeds(aliceDb.collection("technicians").get());

  // Tech can toggle own availability
  await assertSucceeds(
    tech1Db.collection("technicians").doc(TECH1_UID).update({
      available: true,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Tech CANNOT self-verify availabilityVerified
  await assertFails(
    tech1Db.collection("technicians").doc(TECH1_UID).update({
      availabilityVerified: true,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Alice cannot update tech availability
  await assertFails(
    aliceDb.collection("technicians").doc(TECH1_UID).update({
      available: false,
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Booked slots prevent overwriting existing slot (double-booking protection)", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = adminCtx();
  const now = new Date(Date.now() - 1000);
  const slotId = "2026-12-20_0900";

  await assertSucceeds(
    aliceDb.collection("booked_slots").doc(slotId).set({
      scheduledDate: "2026-12-20",
      timeSlot: "09:00",
      orderId: "ord_alice",
      userId: ALICE_UID,
      createdAt: now,
    })
  );

  // Bob cannot overwrite Alice's slot or update or delete it
  await assertFails(
    bobDb.collection("booked_slots").doc(slotId).set({
      scheduledDate: "2026-12-20",
      timeSlot: "09:00",
      orderId: "ord_bob",
      userId: BOB_UID,
      createdAt: now,
    })
  );
  await assertFails(bobDb.collection("booked_slots").doc(slotId).delete());

  // Admin can release the slot
  await assertSucceeds(adminDb.collection("booked_slots").doc(slotId).delete());
});

test("Orders workflow: quote approval ownership, tech scope, no paid=true by customer/tech, message scoping", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const tech1Db = testEnv.authenticatedContext(TECH1_UID).firestore();
  const tech2Db = testEnv.authenticatedContext(TECH2_UID).firestore();
  const adminDb = adminCtx();
  const now = new Date(Date.now() - 2000);

  // Seed verified technicians
  const baseTech = (uid, name) => ({
    userId: uid,
    displayName: name,
    specialties: ["مكيفات"],
    bio: "فني",
    experienceYears: 4,
    completedCount: 10,
    available: true,
    availabilityVerified: true,
    createdAt: now,
    updatedAt: now,
  });
  await assertSucceeds(adminDb.collection("technicians").doc(TECH1_UID).set(baseTech(TECH1_UID, "Tech 1")));
  await assertSucceeds(adminDb.collection("technicians").doc(TECH2_UID).set(baseTech(TECH2_UID, "Tech 2")));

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
    discountPercent: 0,
    estimatedMinDzd: 0,
    estimatedMaxDzd: 0,
    finalPriceDzd: 0,
    quoteAmountDzd: 0,
    quoteStatus: "none",
    status: "pending",
    paid: false,
    createdAt: now,
    updatedAt: now,
  };

  // Customer cannot create order pre-marked paid or with non-zero finalPrice
  await assertFails(aliceDb.collection("orders").doc("bad_ord").set({ ...validOrder, paid: true }));
  await assertFails(aliceDb.collection("orders").doc("bad_ord2").set({ ...validOrder, finalPriceDzd: 3000 }));
  await assertSucceeds(aliceDb.collection("orders").doc("ord_1").set(validOrder));

  // Admin assigns order to TECH1
  await assertSucceeds(
    adminDb.collection("orders").doc("ord_1").update({
      assignedTechUid: TECH1_UID,
      assignedTechName: "Tech 1",
      status: "accepted",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // TECH2 cannot read or update TECH1's assigned order
  await assertFails(tech2Db.collection("orders").doc("ord_1").get());
  await assertFails(tech2Db.collection("orders").doc("ord_1").update({ status: "onway", updatedAt: new Date(Date.now() - 800) }));

  // TECH1 can read, move to diagnosing, send pending quote, and add diagnosis notes
  await assertSucceeds(tech1Db.collection("orders").doc("ord_1").get());
  await assertSucceeds(
    tech1Db.collection("orders").doc("ord_1").update({
      status: "diagnosing",
      updatedAt: new Date(Date.now() - 750),
    })
  );
  await assertSucceeds(
    tech1Db.collection("orders").doc("ord_1").update({
      diagnosisNotes: "تسريب غاز خفيف",
      usedParts: "صمام",
      quoteAmountDzd: 2500,
      quoteNotes: "شحن غاز وتغيير صمام",
      quoteStatus: "pending",
      status: "quote_pending",
      updatedAt: new Date(Date.now() - 700),
    })
  );

  // TECH1 CANNOT mark paid=true!
  await assertFails(
    tech1Db.collection("orders").doc("ord_1").update({
      paid: true,
      updatedAt: new Date(Date.now() - 600),
    })
  );

  // TECH1 CANNOT self-approve quote
  await assertFails(
    tech1Db.collection("orders").doc("ord_1").update({
      quoteStatus: "approved",
      updatedAt: new Date(Date.now() - 600),
    })
  );

  // Bob CANNOT approve Alice's quote
  await assertFails(
    bobDb.collection("orders").doc("ord_1").update({
      quoteStatus: "approved",
      status: "in_progress",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Alice CAN approve her own pending quote, CANNOT mark paid=true
  await assertFails(
    aliceDb.collection("orders").doc("ord_1").update({
      quoteStatus: "approved",
      paid: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    aliceDb.collection("orders").doc("ord_1").update({
      quoteStatus: "approved",
      status: "in_progress",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Messaging scoping
  await assertSucceeds(
    aliceDb.collection("orders").doc("ord_1").collection("messages").doc("msg_1").set({
      orderOwnerUid: ALICE_UID,
      senderUid: ALICE_UID,
      senderName: "أمينة",
      senderRole: "customer",
      text: "ممتاز، بانتظارك",
      createdAt: new Date(Date.now() - 400),
    })
  );
  await assertSucceeds(
    tech1Db.collection("orders").doc("ord_1").collection("messages").doc("msg_2").set({
      orderOwnerUid: ALICE_UID,
      senderUid: TECH1_UID,
      senderName: "Tech 1",
      senderRole: "technician",
      text: "أنا في الطريق الآن",
      createdAt: new Date(Date.now() - 350),
    })
  );
  await assertSucceeds(tech1Db.collection("orders").doc("ord_1").collection("messages").get());
  await assertFails(tech2Db.collection("orders").doc("ord_1").collection("messages").get());
  await assertFails(bobDb.collection("orders").doc("ord_1").collection("messages").where("orderOwnerUid", "==", ALICE_UID).get());

  // Admin completes order & marks paid
  await assertSucceeds(
    adminDb.collection("orders").doc("ord_1").update({
      status: "done",
      finalPriceDzd: 2500,
      paid: true,
      completedAt: new Date(Date.now() - 200),
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Reviews enforce deterministic rev_{orderId} uniqueness when linked to an order", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);
  const baseReview = {
    userId: ALICE_UID,
    authorName: "أمينة",
    rating: 5,
    qualityRating: 5,
    speedRating: 5,
    priceRating: 5,
    cleanlinessRating: 5,
    comment: "خدمة ممتازة واحترافية",
    orderId: "ord_100",
    createdAt: now,
    updatedAt: now,
  };

  // Random doc ID for an order-linked review must fail
  await assertFails(aliceDb.collection("reviews").doc("random_id").set(baseReview));

  // Deterministic rev_{orderId} succeeds once
  await assertSucceeds(aliceDb.collection("reviews").doc("rev_ord_100").set(baseReview));

  // Creating a second review document for the same orderId must fail
  await assertFails(aliceDb.collection("reviews").doc("rev_ord_100_dup").set({ ...baseReview, comment: "محاولة تكرار" }));

  // Another user cannot overwrite Alice's review for ord_100
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("reviews").doc("rev_ord_100").set({ ...baseReview, userId: BOB_UID, comment: "تجاوز" }));
});

test("Admin Control Center: no self-promotion to /admins, tech cannot start repair before quote approval, refusal releases slot, owner confirms proposed slot only", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const tech1Db = testEnv.authenticatedContext(TECH1_UID).firestore();
  const adminDb = adminCtx();
  const now = new Date(Date.now() - 2000);

  // Non-admin CANNOT promote themselves or anyone else to /admins
  await assertFails(aliceDb.collection("admins").doc(ALICE_UID).set({ role: "owner", createdAt: now }));
  await assertFails(tech1Db.collection("admins").doc(TECH1_UID).set({ role: "owner", createdAt: now }));

  // Unverified email matching owner email CANNOT act as admin
  const spoofedOwnerDb = testEnv.authenticatedContext("spoof_uid", {
    email: "ninidztdf20@gmail.com",
    email_verified: false,
  }).firestore();
  await assertFails(spoofedOwnerDb.collection("admins").doc("spoof_uid").set({ role: "owner", createdAt: now }));

  // Seed verified technician
  await assertSucceeds(adminDb.collection("technicians").doc(TECH1_UID).set({
    userId: TECH1_UID,
    displayName: "Tech 1",
    specialties: ["مكيفات"],
    bio: "فني",
    experienceYears: 4,
    completedCount: 10,
    available: true,
    availabilityVerified: true,
    createdAt: now,
    updatedAt: now,
  }));

  const slotOld = "2026-12-22_0900";
  const slotNew = "2026-12-23_1400";
  const baseOrder = {
    orderNumber: "YLP-7777",
    userId: ALICE_UID,
    customerName: "أمينة",
    customerPhone: "0669123456",
    wilaya: "تندوف",
    commune: "حي القصابي",
    deviceType: "مكيف هواء",
    brand: "LG",
    faultTitle: "توقف التبريد",
    scheduledDate: "2026-12-22",
    timeSlot: "09:00",
    slotId: slotOld,
    urgency: "normal",
    discountPercent: 0,
    estimatedMinDzd: 0,
    estimatedMaxDzd: 0,
    finalPriceDzd: 0,
    quoteAmountDzd: 0,
    quoteStatus: "none",
    status: "pending",
    paid: false,
    createdAt: now,
    updatedAt: now,
  };

  await assertSucceeds(aliceDb.collection("orders").doc("ord_cc1").set(baseOrder));
  await assertSucceeds(aliceDb.collection("booked_slots").doc(slotOld).set({
    scheduledDate: "2026-12-22",
    timeSlot: "09:00",
    orderId: "ord_cc1",
    userId: ALICE_UID,
    createdAt: now,
  }));

  // Customer CANNOT self-accept without a proposal or reject own order
  await assertFails(aliceDb.collection("orders").doc("ord_cc1").update({ status: "accepted", updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(aliceDb.collection("orders").doc("ord_cc1").update({ status: "rejected", updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(aliceDb.collection("orders").doc("ord_cc1").update({ paid: true, updatedAt: new Date(Date.now() - 1000) }));

  // Admin assigns order to TECH1
  await assertSucceeds(adminDb.collection("orders").doc("ord_cc1").update({
    assignedTechUid: TECH1_UID,
    assignedTechName: "Tech 1",
    status: "accepted",
    updatedAt: new Date(Date.now() - 1000),
  }));

  // TECH1 CANNOT move to in_progress before quoteStatus == 'approved'
  await assertFails(tech1Db.collection("orders").doc("ord_cc1").update({
    status: "in_progress",
    updatedAt: new Date(Date.now() - 900),
  }));

  // TECH1 sends quote & proposes an alternative slot
  await assertSucceeds(tech1Db.collection("orders").doc("ord_cc1").update({
    quoteAmountDzd: 3200,
    quoteNotes: "تبديل مكثف",
    quoteStatus: "pending",
    status: "quote_pending",
    proposedDate: "2026-12-23",
    proposedTimeSlot: "14:00",
    proposedNote: "متاح غداً بعد الزوال",
    updatedAt: new Date(Date.now() - 800),
  }));

  // Still CANNOT move to in_progress while quoteStatus is 'pending'
  await assertFails(tech1Db.collection("orders").doc("ord_cc1").update({
    status: "in_progress",
    updatedAt: new Date(Date.now() - 750),
  }));

  // Owner CANNOT spoof a different date than proposedDate when confirming proposal
  await assertFails(aliceDb.collection("orders").doc("ord_cc1").update({
    scheduledDate: "2026-12-29",
    timeSlot: "14:00",
    slotId: "2026-12-29_1400",
    proposedDate: null,
    proposedTimeSlot: null,
    proposedNote: null,
    status: "accepted",
    updatedAt: new Date(Date.now() - 700),
  }));

  // Owner CAN confirm the exact proposed alternative slot (clearing proposed* fields)
  await assertSucceeds(aliceDb.collection("orders").doc("ord_cc1").update({
    scheduledDate: "2026-12-23",
    timeSlot: "14:00",
    slotId: slotNew,
    proposedDate: null,
    proposedTimeSlot: null,
    proposedNote: null,
    status: "accepted",
    updatedAt: new Date(Date.now() - 650),
  }));

  // Owner approves quote -> now TECH1 CAN transition to in_progress
  await assertSucceeds(aliceDb.collection("orders").doc("ord_cc1").update({
    quoteStatus: "approved",
    status: "quote_pending",
    updatedAt: new Date(Date.now() - 600),
  }));
  await assertSucceeds(tech1Db.collection("orders").doc("ord_cc1").update({
    status: "in_progress",
    updatedAt: new Date(Date.now() - 550),
  }));

  // Second order: TECH1 refuses with reason and releases its booked_slot
  const slotRefuse = "2026-12-24_1000";
  await assertSucceeds(aliceDb.collection("orders").doc("ord_cc2").set({
    ...baseOrder,
    orderNumber: "YLP-8888",
    scheduledDate: "2026-12-24",
    timeSlot: "10:00",
    slotId: slotRefuse,
  }));
  await assertSucceeds(aliceDb.collection("booked_slots").doc(slotRefuse).set({
    scheduledDate: "2026-12-24",
    timeSlot: "10:00",
    orderId: "ord_cc2",
    userId: ALICE_UID,
    createdAt: now,
  }));
  await assertSucceeds(adminDb.collection("orders").doc("ord_cc2").update({
    assignedTechUid: TECH1_UID,
    assignedTechName: "Tech 1",
    updatedAt: new Date(Date.now() - 500),
  }));

  await assertSucceeds(tech1Db.collection("orders").doc("ord_cc2").update({
    status: "rejected",
    rejectionReason: "خارج نطاق التغطية حالياً",
    updatedAt: new Date(Date.now() - 450),
  }));
  await assertSucceeds(tech1Db.collection("booked_slots").doc(slotRefuse).delete());

  // Closed (rejected) order cannot be mutated further by tech or owner
  await assertFails(tech1Db.collection("orders").doc("ord_cc2").update({
    status: "accepted",
    updatedAt: new Date(Date.now() - 400),
  }));
  await assertFails(aliceDb.collection("orders").doc("ord_cc2").update({
    customerNotes: "محاولة تعديل",
    updatedAt: new Date(Date.now() - 400),
  }));
});

