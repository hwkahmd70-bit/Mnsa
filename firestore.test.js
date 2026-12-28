const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_student_01";
const BOB_UID = "bob_student_02";
const ADMIN_UID = "admin_user_01";
const ADMIN_EMAIL = "hwkahmd70@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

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

test("Unauthenticated users cannot read or write any collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("subjects").where("published", "==", true).get());
  await assertFails(db.collection("exams").where("published", "==", true).get());
  await assertFails(db.collection("questions").where("published", "==", true).get());
});

test("User profile lifecycle, ownership isolation, and anti-escalation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const now = pastDate();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "أحمد علي",
      email: "alice@example.com",
      selectedTrack: "bac_sci",
      totalExamsTaken: 0,
      totalCorrect: 0,
      totalAnswered: 0,
      bestScorePercent: 0,
      streakDays: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject ghost role field
  await assertFails(
    aliceDb.collection("users").doc("evil_uid").set({
      userId: "evil_uid",
      displayName: "Evil",
      selectedTrack: "bac_sci",
      totalExamsTaken: 0,
      totalCorrect: 0,
      totalAnswered: 0,
      bestScorePercent: 0,
      streakDays: 0,
      role: "admin",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Owner partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      selectedTrack: "grade_9",
      totalExamsTaken: 1,
      totalCorrect: 8,
      totalAnswered: 10,
      bestScorePercent: 80,
      streakDays: 1,
      lastExamAt: pastDate(1000),
      updatedAt: pastDate(1000),
    })
  );

  // Immutable createdAt mutation fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: pastDate(100),
      updatedAt: pastDate(100),
    })
  );

  // Cross-user PII read/write fails
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ selectedTrack: "bac_lit", updatedAt: pastDate(500) }));
  await assertFails(bobDb.collection("users").get());
});

test("Exam attempts are immutable and scoped to owner", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const attemptRef = aliceDb.collection("users").doc(ALICE_UID).collection("attempts").doc("att_1");

  await assertSucceeds(
    attemptRef.set({
      examId: "exam_math_1",
      examTitle: "نموذج رياضيات 2025",
      subjectId: "subj_math_sci",
      subjectName: "الرياضيات",
      track: "bac_sci",
      score: 9,
      totalQuestions: 10,
      scorePercent: 90,
      durationSeconds: 420,
      mode: "timed",
      wrongQuestionIds: ["q_03"],
      createdAt: pastDate(),
    })
  );

  // List by owner succeeds even without extra filter
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("attempts").get());
  // Update forbidden (terminal state)
  await assertFails(attemptRef.update({ score: 10, scorePercent: 100 }));
  // Bob denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("attempts").get());
});

test("Bookmarks scoped to owner", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("q_1").set({
      questionId: "q_1",
      subjectId: "subj_phys",
      subjectName: "الفيزياء",
      track: "bac_sci",
      questionText: "ما هي وحدة قياس التدفق المغناطيسي؟",
      createdAt: pastDate(),
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("q_1").delete());
});

test("Admin email spoofing rejected; verified admin manages curriculum; student reads published only", async () => {
  const spoofAdminDb = testEnv.authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const studentDb = testEnv.authenticatedContext(ALICE_UID, { email: "student@example.com", email_verified: true }).firestore();
  const now = pastDate();

  const subjectPayload = {
    nameAr: "الرياضيات",
    track: "bac_sci",
    iconKey: "math",
    colorHex: "#0F5C4D",
    questionCount: 10,
    examCount: 2,
    orderIndex: 1,
    published: true,
    createdAt: now,
    updatedAt: now,
  };

  // Unverified spoof rejected
  await assertFails(spoofAdminDb.collection("subjects").doc("s_math").set(subjectPayload));
  // Student write rejected
  await assertFails(studentDb.collection("subjects").doc("s_math").set(subjectPayload));
  // Verified admin creates published and draft subjects
  await assertSucceeds(adminDb.collection("subjects").doc("s_math").set(subjectPayload));
  await assertSucceeds(adminDb.collection("subjects").doc("s_draft").set({ ...subjectPayload, published: false }));

  // Student filtered published query succeeds; unfiltered or draft get fails
  await assertSucceeds(studentDb.collection("subjects").where("published", "==", true).get());
  await assertFails(studentDb.collection("subjects").get());
  await assertFails(studentDb.collection("subjects").doc("s_draft").get());

  // Verified admin creates exam & question
  await assertSucceeds(
    adminDb.collection("exams").doc("ex_1").set({
      title: "امتحان الفيزياء النصفي",
      description: "أسئلة شاملة للوحدات الأولى",
      track: "bac_sci",
      subjectId: "s_math",
      subjectName: "الرياضيات",
      durationMinutes: 30,
      questionCount: 5,
      difficulty: "medium",
      yearLabel: "دورة 2025",
      published: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(studentDb.collection("exams").where("published", "==", true).get());

  await assertSucceeds(
    adminDb.collection("questions").doc("q_1").set({
      track: "bac_sci",
      subjectId: "s_math",
      subjectName: "الرياضيات",
      examId: "ex_1",
      text: "ما مشتق التابع f(x) = x² عند x = 3؟",
      options: ["3", "6", "9", "12"],
      correctIndex: 1,
      explanation: "مشتق x² هو 2x، وعند x = 3 يكون الناتج 6.",
      difficulty: "easy",
      topicTag: "الاشتقاق",
      published: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  // Reject out-of-bounds correctIndex
  await assertFails(
    adminDb.collection("questions").doc("q_bad").set({
      track: "bac_sci",
      subjectId: "s_math",
      subjectName: "الرياضيات",
      examId: "ex_1",
      text: "سؤال تجريبي",
      options: ["أ", "ب"],
      correctIndex: 4,
      explanation: "",
      difficulty: "easy",
      topicTag: "",
      published: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  // Reject future timestamp
  await assertFails(
    adminDb.collection("subjects").doc("s_future").set({
      ...subjectPayload,
      createdAt: new Date(Date.now() + 120000),
      updatedAt: new Date(Date.now() + 120000),
    })
  );
  await assertSucceeds(studentDb.collection("questions").where("published", "==", true).get());
  await assertSucceeds(adminDb.collection("subjects").get());
});

test("Server-side owner/admin protection blocks all student escalation and private AI rooms", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const studentDb = testEnv.authenticatedContext(ALICE_UID, { email: "student@example.com", email_verified: true }).firestore();
  const otherStudentDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const now = pastDate();

  // Client can never write or list /admins registry (even admin!)
  await assertFails(studentDb.collection("admins").doc(ALICE_UID).set({ role: "admin" }));
  await assertFails(adminDb.collection("admins").doc(BOB_UID).set({ role: "admin" }));
  await assertFails(studentDb.collection("admins").get());
  await assertSucceeds(studentDb.collection("admins").doc(ALICE_UID).get()); // returns non-existent doc cleanly
  await assertFails(otherStudentDb.collection("admins").doc(ALICE_UID).get());

  // PDF imports & AI drafts are strictly owner/admin only
  await assertSucceeds(
    adminDb.collection("pdf_imports").doc("job_1").set({
      fileName: "math_ch1.pdf",
      track: "bac_sci",
      status: "ready",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(studentDb.collection("pdf_imports").doc("job_1").get());
  await assertFails(studentDb.collection("pdf_imports").get());
  await assertFails(studentDb.collection("pdf_imports").doc("job_2").set({ fileName: "hack.pdf" }));

  await assertSucceeds(
    adminDb.collection("ai_drafts").doc("draft_1").set({
      jobId: "job_1",
      text: "سؤال مسودة غير منشور",
      published: false,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(studentDb.collection("ai_drafts").doc("draft_1").get());
  await assertFails(studentDb.collection("ai_drafts").get());
  await assertFails(studentDb.collection("ai_drafts").doc("draft_1").delete());

  // Admin logs are owner-only and immutable
  await assertSucceeds(
    adminDb.collection("admin_logs").doc("log_1").set({
      action: "تحديث إعدادات",
      target: "app_settings",
      details: "تفعيل إظهار الحلول",
      actorUid: ADMIN_UID,
      createdAt: now,
    })
  );
  await assertFails(studentDb.collection("admin_logs").get());
  await assertFails(adminDb.collection("admin_logs").doc("log_1").update({ action: "tamper" }));
  await assertFails(adminDb.collection("admin_logs").doc("log_1").delete());

  // App settings writable only by owner/admin
  await assertSucceeds(
    adminDb.collection("app_settings").doc("global").set({
      showCorrectAnswersAfterExam: true,
      updatedAt: now,
    })
  );
  await assertSucceeds(studentDb.collection("app_settings").doc("global").get());
  await assertFails(studentDb.collection("app_settings").doc("global").set({
    showCorrectAnswersAfterExam: false,
    updatedAt: now,
  }));

  // Student AI messages strictly isolated per user and locked to assistantMode='student_tutor'
  await assertSucceeds(
    studentDb.collection("users").doc(ALICE_UID).collection("student_ai_messages").doc("msg_1").set({
      role: "user",
      content: "اشرح لي النواس المرن",
      track: "bac_sci",
      subjectName: "الفيزياء",
      assistantMode: "student_tutor",
      createdAt: now,
    })
  );
  await assertFails(
    studentDb.collection("users").doc(ALICE_UID).collection("student_ai_messages").doc("msg_spoof").set({
      role: "user",
      content: "تجاوز الصلاحيات",
      track: "bac_sci",
      assistantMode: "owner_admin",
      createdAt: now,
    })
  );
  await assertFails(otherStudentDb.collection("users").doc(ALICE_UID).collection("student_ai_messages").get());
  await assertFails(adminDb.collection("users").doc(ALICE_UID).collection("student_ai_messages").get());

  // Units & lessons readable by students only when published
  await assertSucceeds(
    adminDb.collection("units").doc("u_pub").set({
      subjectId: "subj_sci_math",
      subjectName: "الرياضيات",
      track: "bac_sci",
      title: "النهايات",
      orderIndex: 1,
      published: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    adminDb.collection("units").doc("u_draft").set({
      subjectId: "subj_sci_math",
      subjectName: "الرياضيات",
      track: "bac_sci",
      title: "مسودة وحدة",
      orderIndex: 2,
      published: false,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(studentDb.collection("units").where("published", "==", true).get());
  await assertFails(studentDb.collection("units").doc("u_draft").get());
  await assertFails(studentDb.collection("units").doc("u_hack").set({ title: "hack" }));
});

