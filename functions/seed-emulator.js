const { initializeApp } = require("firebase-admin/app");
const { getAuth } = require("firebase-admin/auth");
const { getFirestore, Timestamp } = require("firebase-admin/firestore");

if (process.env.FIRESTORE_EMULATOR_HOST !== "127.0.0.1:8085" ||
    process.env.FIREBASE_AUTH_EMULATOR_HOST !== "127.0.0.1:9099") {
  throw new Error("Seed só pode ser executado contra os emuladores locais.");
}

const PROJECT_ID = "demo-gconta-local";
const DATABASE_ID = "ai-studio-android-gcontacr-66472450-3967-4300-8bf2-94d86a533485";
const EMAIL = "admin@local.test";
const PASSWORD = "localdev123";
const CLIENT_ID = "cliente_demo_local";

async function main() {
  initializeApp({ projectId: PROJECT_ID });
  const auth = getAuth();
  const db = getFirestore(undefined, DATABASE_ID);
  let user;
  try {
    user = await auth.getUserByEmail(EMAIL);
    user = await auth.updateUser(user.uid, { password: PASSWORD, displayName: "Conta Demonstração Local" });
  } catch (error) {
    if (error.code !== "auth/user-not-found") throw error;
    user = await auth.createUser({ email: EMAIL, password: PASSWORD, displayName: "Conta Demonstração Local", emailVerified: true });
  }

  const now = Timestamp.now();
  const profileRef = db.doc(`users/${user.uid}`);
  await profileRef.set({
    userId: user.uid,
    email: EMAIL,
    displayName: "Conta Demonstração Local",
    role: "ADMIN",
    active: true,
    twoFactorEnabled: false,
    emulatorTestUser: true,
    lgpdConsentAccepted: true,
    preferredLanguage: "pt",
    darkMode: "system",
    createdAt: now,
    updatedAt: now,
  }, { merge: true });

  await db.doc(`users/${user.uid}/clients/${CLIENT_ID}`).set({
    userId: user.uid,
    companyName: "Empresa Demo Local Ltda",
    tradeName: "Empresa Demo",
    cnpj: "12345678000195",
    email: "financeiro@empresa-demo.local",
    phone: "61999990000",
    taxRegime: "SIMPLES",
    accountantOwner: "Equipe demonstração",
    monthlyFeeBrl: 850,
    active: true,
    notes: "Dados fictícios para testar o MVP local.",
    createdAt: now,
    updatedAt: now,
  });

  await db.doc(`users/${user.uid}/departments/fiscal_demo`).set({
    userId: user.uid,
    name: "Fiscal",
    code: "FISCAL",
    description: "Departamento de demonstração",
    managerStaffId: "",
    managerName: "",
    slaHoursDefault: 48,
    active: true,
    createdAt: now,
    updatedAt: now,
  });

  await db.doc(`users/${user.uid}/tax_deadlines/das_demo`).set({
    userId: user.uid,
    clientName: "Empresa Demo Local Ltda",
    obligationCode: "DAS",
    description: "DAS de demonstração para este mês",
    dueDateEpochMs: Date.now() + 7 * 24 * 60 * 60 * 1000,
    amountBrl: 420.5,
    status: "UPCOMING",
    alertSent: false,
    createdAt: now,
    updatedAt: now,
  });

  console.log(`Usuário demo: ${EMAIL} / ${PASSWORD}`);
  console.log(`Cliente demo: ${CLIENT_ID}`);
  console.log("Dados gravados nos emuladores locais.");
}

main().catch((error) => {
  console.error(error);
  process.exitCode = 1;
});
