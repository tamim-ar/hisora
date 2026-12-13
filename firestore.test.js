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

test("Unauthenticated users cannot read or write any user collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("transactions").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("transactions")
      .doc("tx_1")
      .set({
        userId: ALICE_UID,
        type: "EXPENSE",
        amount: 50.0,
        dateMillis: Date.now(),
        dateKey: "2026-12-13",
        yearMonth: "2026-12",
        year: 2026,
        description: "Coffee",
        paymentMethodId: "pm_cash",
        paymentMethodName: "Cash",
        categoryId: "cat_personal",
        categoryName: "Personal",
        createdAt: now,
        updatedAt: now,
      })
  );
});

test("Cross-user isolation: Bob cannot read or mutate Alice's profile, sources, categories, transactions, or budgets", async () => {
  const now = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      currencyCode: "USD",
      currencySymbol: "$",
      themePreference: "SYSTEM",
      budgetAlertPercent: 80,
      autoProcessRecurring: true,
      weekStartDay: 1,
      seededDefaults: true,
      createdAt: now,
      updatedAt: now,
    });
    await db
      .collection("users")
      .doc(ALICE_UID)
      .collection("transactions")
      .doc("tx_alice")
      .set({
        userId: ALICE_UID,
        type: "INCOME",
        amount: 4200.0,
        dateMillis: Date.now(),
        dateKey: "2026-12-01",
        yearMonth: "2026-12",
        year: 2026,
        description: "December Salary",
        paymentMethodId: "pm_bank",
        paymentMethodName: "Bank Transfer",
        sourceId: "src_salary",
        sourceName: "Salary",
        createdAt: now,
        updatedAt: now,
      });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("transactions").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("transactions")
      .doc("tx_alice")
      .update({ amount: 9999.0, updatedAt: new Date(Date.now() - 1000) })
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("transactions")
      .doc("tx_alice")
      .delete()
  );
});

test("UserProfile: valid Kotlin create & partial update succeed; ghost field & future timestamp fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      currencyCode: "USD",
      currencySymbol: "$",
      themePreference: "DARK",
      budgetAlertPercent: 80,
      autoProcessRecurring: true,
      weekStartDay: 1,
      seededDefaults: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      currencyCode: "EUR",
      currencySymbol: "€",
      seededDefaults: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      currencyCode: "GBP",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("IncomeSources, ExpenseCategories, PaymentMethods: valid CRUD and strict field validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("incomeSources")
      .doc("src_salary")
      .set({
        userId: ALICE_UID,
        name: "Salary",
        iconKey: "salary",
        colorHex: "#10B981",
        baseEarnings: true,
        active: true,
        archived: false,
        defaultItem: true,
        sortOrder: 0,
        createdAt: created,
        updatedAt: created,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("incomeSources")
      .doc("src_salary")
      .update({
        name: "Primary Salary",
        active: true,
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Reject @DocumentId 'id' inside document body
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("expenseCategories")
      .doc("cat_living")
      .set({
        id: "cat_living",
        userId: ALICE_UID,
        name: "Living",
        iconKey: "living",
        colorHex: "#F59E0B",
        active: true,
        archived: false,
        defaultItem: true,
        sortOrder: 1,
        createdAt: created,
        updatedAt: created,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("expenseCategories")
      .doc("cat_living")
      .set({
        userId: ALICE_UID,
        name: "Living",
        iconKey: "living",
        colorHex: "#F59E0B",
        active: true,
        archived: false,
        defaultItem: true,
        sortOrder: 1,
        createdAt: created,
        updatedAt: created,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("paymentMethods")
      .doc("pm_card")
      .set({
        userId: ALICE_UID,
        name: "Card",
        methodType: "CARD",
        iconKey: "card",
        colorHex: "#3B82F6",
        active: true,
        archived: false,
        defaultItem: true,
        sortOrder: 3,
        createdAt: created,
        updatedAt: created,
      })
  );
});

test("Transactions: income requires sourceId; expense requires categoryId; amount must be > 0", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Valid expense
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("transactions")
      .doc("tx_exp_1")
      .set({
        userId: ALICE_UID,
        type: "EXPENSE",
        amount: 125.5,
        dateMillis: Date.now(),
        dateKey: "2026-12-13",
        yearMonth: "2026-12",
        year: 2026,
        description: "Groceries",
        paymentMethodId: "pm_card",
        paymentMethodName: "Card",
        categoryId: "cat_living",
        categoryName: "Living",
        createdAt: created,
        updatedAt: created,
      })
  );

  // Invalid negative/zero amount
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("transactions")
      .doc("tx_bad_amt")
      .set({
        userId: ALICE_UID,
        type: "EXPENSE",
        amount: 0,
        dateMillis: Date.now(),
        dateKey: "2026-12-13",
        yearMonth: "2026-12",
        year: 2026,
        description: "Zero",
        paymentMethodId: "pm_card",
        paymentMethodName: "Card",
        categoryId: "cat_living",
        categoryName: "Living",
        createdAt: created,
        updatedAt: created,
      })
  );

  // Invalid EXPENSE missing categoryId
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("transactions")
      .doc("tx_bad_exp")
      .set({
        userId: ALICE_UID,
        type: "EXPENSE",
        amount: 40.0,
        dateMillis: Date.now(),
        dateKey: "2026-12-13",
        yearMonth: "2026-12",
        year: 2026,
        description: "Missing category",
        paymentMethodId: "pm_card",
        paymentMethodName: "Card",
        sourceId: "src_salary",
        sourceName: "Salary",
        createdAt: created,
        updatedAt: created,
      })
  );

  // Valid list query
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").get()
  );
});

test("Budgets & RecurringTransactions: valid create, update, and delete", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("budgets")
      .doc("2026-12_cat_living")
      .set({
        userId: ALICE_UID,
        yearMonth: "2026-12",
        kind: "CATEGORY",
        categoryId: "cat_living",
        categoryName: "Living",
        limitAmount: 1500.0,
        alertThresholdPercent: 80,
        createdAt: created,
        updatedAt: created,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("recurringTransactions")
      .doc("rec_rent")
      .set({
        userId: ALICE_UID,
        type: "EXPENSE",
        amount: 1200.0,
        description: "Monthly Apartment Rent",
        paymentMethodId: "pm_bank",
        paymentMethodName: "Bank Transfer",
        categoryId: "cat_living",
        categoryName: "Living",
        frequency: "MONTHLY",
        startDateMillis: Date.now() - 86400000,
        nextDueDateMillis: Date.now(),
        active: true,
        createdAt: created,
        updatedAt: created,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("recurringTransactions")
      .doc("rec_rent")
      .delete()
  );
});
