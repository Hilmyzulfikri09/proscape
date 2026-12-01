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

function pastDate(msOffset = 2000) {
  return new Date(Date.now() - msOffset);
}

test("Unauthenticated user: denied across all user collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("tasks").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("tasks").doc("t1").set({
      userId: ALICE_UID,
      title: "Hack",
      category: "BELAJAR",
      quadrant: "Q1_DO_NOW",
      dueLabel: "Besok",
      estimatedPomodoros: 2,
      completedPomodoros: 0,
      done: false,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("User profile: owner create, partial update, and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Rahandra",
      dailyFocusGoalMinutes: 60,
      dailyTaskGoal: 4,
      onboardingDone: false,
      reminderEnabled: false,
      reminderHour: 19,
      reminderMinute: 30,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Partial update allowed fields
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      onboardingDone: true,
      dailyFocusGoalMinutes: 90,
      updatedAt: pastDate(1000),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );

  // Cross-user read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Bob",
      updatedAt: pastDate(500),
    })
  );
});

test("Priority tasks: owner CRUD, quadrant move, shadow field & @DocumentId id rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_1").set({
      userId: ALICE_UID,
      title: "Ringkas Bab 3 Biologi",
      category: "BELAJAR",
      quadrant: "Q1_DO_NOW",
      dueLabel: "Besok 07.00",
      estimatedPomodoros: 2,
      completedPomodoros: 0,
      done: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Move quadrant + mark done
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_1").update({
      quadrant: "Q2_SCHEDULE",
      done: true,
      completedPomodoros: 2,
      updatedAt: pastDate(1000),
    })
  );

  // Reject extra `id` field (@DocumentId guard)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_2").set({
      id: "task_2",
      userId: ALICE_UID,
      title: "Bad payload",
      category: "TUGAS",
      quadrant: "Q1_DO_NOW",
      dueLabel: "",
      estimatedPomodoros: 1,
      completedPomodoros: 0,
      done: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_3").set({
      userId: ALICE_UID,
      title: "Future time",
      category: "TUGAS",
      quadrant: "Q1_DO_NOW",
      dueLabel: "",
      estimatedPomodoros: 1,
      completedPomodoros: 0,
      done: false,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject invalid enum
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_4").set({
      userId: ALICE_UID,
      title: "Invalid quadrant",
      category: "TUGAS",
      quadrant: "Q9_UNKNOWN",
      dueLabel: "",
      estimatedPomodoros: 1,
      completedPomodoros: 0,
      done: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Owner list query succeeds; cross-user fails
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("tasks").get()
  );
});

test("Assessments, FocusSessions, Reflections, and CounselingRequests follow ownership & bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(5000);

  // Assessment create
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("assessments").doc("a1").set({
      userId: ALICE_UID,
      procrastinationScore: 62,
      riskLevel: "SITUASIONAL",
      mainDistraction: "Gawai & Media Sosial",
      scoreStart: 55,
      scoreFocus: 48,
      scorePriority: 70,
      scoreRhythm: 60,
      recommendedStrategy: "Gunakan mode Fokus Ringan 15 menit dan jauhkan ponsel saat mulai belajar.",
      createdAt: ts,
    })
  );

  // FocusSession create
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("focusSessions").doc("f1").set({
      userId: ALICE_UID,
      taskId: "task_1",
      taskTitle: "Ringkas Bab 3 Biologi",
      mode: "KLASIK_25",
      durationMinutes: 25,
      dateKey: "2026-11-30",
      createdAt: ts,
    })
  );

  // Reflection create
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reflections").doc("r1").set({
      userId: ALICE_UID,
      moodBefore: "CEMAS",
      moodAfter: "TENANG",
      obstacle: "Notifikasi chat grup kelas",
      winNote: "Berhasil menyelesaikan 1 sesi 25 menit tanpa membuka media sosial.",
      dateKey: "2026-11-30",
      createdAt: ts,
    })
  );

  // CounselingRequest create & update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("counselingRequests").doc("c1").set({
      userId: ALICE_UID,
      topic: "Prokrastinasi Akademik",
      preferredSlot: "Rabu, 10.00 WIB",
      notes: "Ingin berdiskusi strategi membagi waktu OSIS dan persiapan ujian.",
      counselorName: "Guru BK",
      status: "MENUNGGU",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("counselingRequests").doc("c1").update({
      status: "SELESAI",
      updatedAt: pastDate(1000),
    })
  );

  // Terminal state lock: cannot update once SELESAI
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("counselingRequests").doc("c1").update({
      status: "MENUNGGU",
      updatedAt: pastDate(500),
    })
  );

  // Cross-user read denied on counseling request
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("counselingRequests").doc("c1").get()
  );
});
