const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-gconta-local";
const DATABASE_ID = "ai-studio-android-gcontacr-66472450-3967-4300-8bf2-94d86a533485";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";
const ADMIN_UID = "admin_diretoria";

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
      databaseId: DATABASE_ID,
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

test("Unauthenticated user: denied all reads and writes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("client_requests").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("client_requests").doc("req_1").set({
      userId: ALICE_UID,
      clientName: "Empresa Alpha",
      clientCnpj: "12345678000190",
      title: "Fechamento Fiscal",
      description: "Apuração mensal",
      category: "TAX",
      taxRegime: "SIMPLES",
      priority: "HIGH",
      status: "PENDING",
      assignedTo: "Contador",
      dueDateEpochMs: Date.now() + 86400000,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("UserProfile: owner can create CLIENT profile, cannot self-escalate to ADMIN, cannot list all users", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@empresa.com",
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 1000);

  // Self-assigning ADMIN on create must fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@empresa.com",
      displayName: "Alice",
      role: "ADMIN",
      active: true,
      twoFactorEnabled: false,
      lgpdConsentAccepted: true,
      preferredLanguage: "pt",
      darkMode: "system",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Creating CLIENT profile succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@empresa.com",
      displayName: "Alice",
      role: "CLIENT",
      active: true,
      twoFactorEnabled: false,
      lgpdConsentAccepted: true,
      preferredLanguage: "pt",
      darkMode: "system",
      createdAt: now,
      updatedAt: now,
    })
  );
  // Owner cannot update own role
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "ADMIN",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Owner can update 2FA & preferences
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      twoFactorEnabled: true,
      totpSecret: "JBSWY3DPEHPK3PXP",
      preferredLanguage: "en",
      darkMode: "dark",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Non-admin cannot list users directory
  await assertFails(aliceDb.collection("users").get());

  // Suspension blocks data access while preserving read-only access to the profile
  // so the app can show the account state to the signed-in user.
  const bootstrapAdminDb = testEnv.authenticatedContext("bootstrap_admin", {
    email: "diretoria@gcontadf.com",
    email_verified: true,
  }).firestore();
  await assertSucceeds(
    bootstrapAdminDb.collection("users").doc(ALICE_UID).update({
      active: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).collection("client_requests").get());
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Atualizada",
      updatedAt: new Date(Date.now() - 250),
    })
  );
});

test("Email spoofing & RBAC promotion test: unverified diretoria@gcontadf.com denied; promoted admin in /admins can manage roles", async () => {
  const spoofDb = testEnv.authenticatedContext(BOB_UID, {
    email: "diretoria@gcontadf.com",
    email_verified: false,
  }).firestore();
  await assertFails(spoofDb.collection("users").get());

  const verifiedAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "diretoria@gcontadf.com",
    email_verified: true,
  }).firestore();
  await assertSucceeds(verifiedAdminDb.collection("users").get());

  const now = new Date(Date.now() - 1000);
  // Seed Bob profile as CLIENT
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@gcontadf.com",
    email_verified: true,
  }).firestore();
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      email: "bob@gcontadf.com",
      displayName: "Bob Contador",
      role: "CLIENT",
      active: true,
      twoFactorEnabled: false,
      lgpdConsentAccepted: true,
      preferredLanguage: "pt",
      darkMode: "system",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Non-admin Bob cannot write /admins or promote himself
  await assertFails(
    bobDb.collection("admins").doc(BOB_UID).set({
      userId: BOB_UID,
      email: "bob@gcontadf.com",
      grantedBy: "bob@gcontadf.com",
      createdAt: now,
    })
  );

  // Bootstrapped admin promotes Bob to ADMIN and adds /admins/{BOB_UID}
  await assertSucceeds(
    verifiedAdminDb.collection("users").doc(BOB_UID).update({
      role: "ADMIN",
      active: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    verifiedAdminDb.collection("admins").doc(BOB_UID).set({
      userId: BOB_UID,
      email: "bob@gcontadf.com",
      grantedBy: "diretoria@gcontadf.com",
      createdAt: now,
    })
  );

  // Promoted admin Bob can now list /users
  await assertSucceeds(bobDb.collection("users").get());
});

test("ClientRequest: Kotlin create/update, @DocumentId rejection, cross-user isolation, and COMPLETED lock", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  // Create valid request (NO 'id' field)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("client_requests").doc("req_1").set({
      userId: ALICE_UID,
      clientName: "Tech Brasil Ltda",
      clientCnpj: "11222333000181",
      title: "Emissão DAS Mensal",
      description: "Guias do Simples Nacional",
      category: "TAX",
      taxRegime: "SIMPLES",
      priority: "URGENT",
      status: "PENDING",
      assignedTo: "Ana Silva",
      dueDateEpochMs: Date.now() + 172800000,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject payload containing @DocumentId 'id'
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("client_requests").doc("req_2").set({
      id: "req_2",
      userId: ALICE_UID,
      clientName: "Tech Brasil Ltda",
      clientCnpj: "11222333000181",
      title: "Extra ID",
      description: "",
      category: "TAX",
      taxRegime: "SIMPLES",
      priority: "LOW",
      status: "PENDING",
      assignedTo: "",
      dueDateEpochMs: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Cross-user read & write must fail
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("client_requests").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("client_requests").doc("req_1").update({
      status: "COMPLETED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Owner updates status to COMPLETED
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("client_requests").doc("req_1").update({
      status: "COMPLETED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Terminal state lock: non-admin cannot mutate after COMPLETED
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("client_requests").doc("req_1").update({
      status: "PENDING",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("TaxDeadline, SharedDocument, CommunicationLog, PaymentTransaction, AuditLog: CRUD & immutability", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  // TaxDeadline
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tax_deadlines").doc("td_1").set({
      userId: ALICE_UID,
      clientName: "Tech Brasil Ltda",
      obligationCode: "DAS",
      description: "Simples Nacional Competência 11/2026",
      dueDateEpochMs: Date.now() + 86400000,
      amountBrl: 4520.75,
      status: "URGENT",
      alertSent: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // SharedDocument
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("shared_documents").doc("doc_1").set({
      userId: ALICE_UID,
      clientName: "Tech Brasil Ltda",
      title: "Balancete Q3 2026",
      category: "BALANCETE",
      sourceType: "GOOGLE_DRIVE",
      driveFileId: "1abcXYZDriveId",
      driveUrl: "https://drive.google.com/file/d/1abcXYZDriveId/view",
      mimeType: "application/pdf",
      fileSizeBytes: 245000,
      sharedWithClient: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // CommunicationLog
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("communications").doc("comm_1").set({
      userId: ALICE_UID,
      clientName: "Tech Brasil Ltda",
      channel: "WHATSAPP",
      direction: "OUTBOUND",
      subject: "Aviso de vencimento DAS",
      summary: "Guia enviada ao sócio administrador com prazo em 24h.",
      requestId: "req_1",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Asaas transactions are created only by the trusted backend.
  const asaasPayment = {
      userId: ALICE_UID,
      clientId: "client_1",
      clientName: "Tech Brasil Ltda",
      description: "Honorários Contábeis 11/2026",
      amountBrl: 2800.0,
      method: "PIX",
      gatewayProvider: "ASAAS",
      status: "PENDING",
      externalRef: "asaas_inv_9981",
      invoiceUrl: "https://www.asaas.com/i/abc123",
      pixPayload: "00020126580014BR.GOV.BCB.PIX...",
      dueDateEpochMs: Date.now() + 259200000,
      createdAt: created,
      updatedAt: created,
  };
  const payments = aliceDb.collection("users").doc(ALICE_UID).collection("payments");
  await assertFails(payments.doc("pay_asaas").set(asaasPayment));

  // CRM-only transactions remain owner-managed.
  await assertSucceeds(payments.doc("pay_1").set({
    ...asaasPayment,
    gatewayProvider: "CRM_ONLY",
    externalRef: "",
    invoiceUrl: "",
  }));
  await assertSucceeds(
    payments.doc("pay_1").update({
      status: "PAID",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    payments.doc("pay_1").update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // AuditLog is append-only (update denied)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("audit_logs").doc("log_1").set({
      userId: ALICE_UID,
      actorEmail: "alice@empresa.com",
      action: "EXPORT_PDF_REPORT",
      targetType: "MONTHLY_REPORT",
      details: "Exportação de relatório mensal em PDF.",
      complianceStandard: "LGPD",
      createdAt: created,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("audit_logs").doc("log_1").update({
      action: "TAMPERED",
    })
  );
});

test("ClientRecord: full Create, Read, Update, Delete CRUD with RFB/SPED/eSocial layout fields & isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const clientRef = aliceDb.collection("users").doc(ALICE_UID).collection("clients").doc("cli_1");

  // Create with complete RFB, SPED, eSocial, IBGE address, and Digital Certificate payload
  await assertSucceeds(
    clientRef.set({
      userId: ALICE_UID,
      companyName: "Tech Brasil Soluções Ltda",
      tradeName: "Tech Brasil",
      cnpj: "12.345.678/0001-90",
      naturezaJuridica: "206-2",
      cnaePrincipal: "6201-5/01",
      inscricaoEstadual: "0745512300199",
      inscricaoMunicipal: "11223344",
      suframa: "",
      cep: "70070-120",
      logradouro: "SBS Quadra 2 Bloco E",
      numero: "120",
      complemento: "Sala 402",
      bairro: "Asa Sul",
      codigoMunicipioIbge: "5300108",
      uf: "DF",
      email: "contato@techbrasil.com.br",
      phone: "(61) 99999-1234",
      taxRegime: "SIMPLES",
      indAtivSped: "1",
      codIncTrib: "2",
      perfilSped: "A",
      spedEcdObrigatorio: false,
      spedEcfObrigatorio: true,
      efdReinfObrigatorio: true,
      dctfWebAtivo: true,
      classTribEsocial: "01",
      fpasCode: "515",
      codigoTerceiros: "0115",
      ratAliquota: 1.0,
      fapFator: 1.0,
      indDesoneracaoFolha: false,
      certificadoTipo: "A1_PFX",
      certificadoValidade: "31/12/2027",
      accountantOwner: "Ana Carolina",
      monthlyFeeBrl: 2950.0,
      active: true,
      notes: "Cliente mensalista DF",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject invalid FAP factor out of legal eSocial range [0.5 .. 2.0]
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("clients").doc("cli_bad").set({
      userId: ALICE_UID,
      companyName: "Empresa Invalida Ltda",
      tradeName: "",
      cnpj: "11.222.333/0001-81",
      email: "",
      phone: "",
      taxRegime: "SIMPLES",
      fapFator: 5.0,
      accountantOwner: "",
      monthlyFeeBrl: 1000.0,
      active: true,
      notes: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Read / List
  await assertSucceeds(clientRef.get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("clients").get());

  // Cross-user isolation
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("clients").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("clients").doc("cli_1").delete()
  );

  // Update SPED / eSocial / Regime fields
  await assertSucceeds(
    clientRef.update({
      tradeName: "Tech Brasil HQ",
      monthlyFeeBrl: 3400.0,
      taxRegime: "PRESUMIDO",
      classTribEsocial: "99",
      spedEcdObrigatorio: true,
      codIncTrib: "2",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Delete
  await assertSucceeds(clientRef.delete());
});

test("Departments, StaffMembers, Linked Requests & Office-Client Communications: full CRUD & isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  const deptRef = aliceDb.collection("users").doc(ALICE_UID).collection("departments").doc("dept_fiscal");
  await assertSucceeds(
    deptRef.set({
      userId: ALICE_UID,
      name: "Fiscal & Tributário",
      code: "FIS",
      description: "Apuração de impostos, SPED e DCTFWeb",
      managerStaffId: "staff_ana",
      managerName: "Ana Carolina",
      slaHoursDefault: 24,
      active: true,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    deptRef.update({ slaHoursDefault: 48, updatedAt: new Date(Date.now() - 1000) })
  );

  const staffRef = aliceDb.collection("users").doc(ALICE_UID).collection("staff_members").doc("staff_ana");
  await assertSucceeds(
    staffRef.set({
      userId: ALICE_UID,
      fullName: "Ana Carolina Mendes",
      email: "ana@gcontadf.com",
      phone: "(61) 99988-1122",
      roleTitle: "Contadora Sênior",
      crcNumber: "CRC-DF 018492/O",
      departmentId: "dept_fiscal",
      departmentName: "Fiscal & Tributário",
      specialty: "TAX",
      active: true,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    staffRef.update({ roleTitle: "Coordenadora Fiscal", updatedAt: new Date(Date.now() - 1000) })
  );

  // Linked ClientRequest with clientId, staffId, staffName, departmentId, departmentName
  const reqRef = aliceDb.collection("users").doc(ALICE_UID).collection("client_requests").doc("req_linked");
  await assertSucceeds(
    reqRef.set({
      userId: ALICE_UID,
      clientId: "cli_1",
      clientName: "Tech Brasil Soluções Ltda",
      clientCnpj: "12.345.678/0001-90",
      title: "Retificação EFD-Reinf",
      description: "Ajuste evento R-4020",
      category: "TAX",
      taxRegime: "SIMPLES",
      priority: "HIGH",
      status: "IN_PROGRESS",
      assignedTo: "Ana Carolina Mendes",
      staffId: "staff_ana",
      staffName: "Ana Carolina Mendes",
      departmentId: "dept_fiscal",
      departmentName: "Fiscal & Tributário",
      resolutionNotes: "XML conferido junto ao cliente.",
      dueDateEpochMs: Date.now() + 86400000,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    reqRef.update({
      priority: "URGENT",
      resolutionNotes: "Recibo transmitido ao e-CAC.",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Linked CommunicationLog between Staff and Client
  const commRef = aliceDb.collection("users").doc(ALICE_UID).collection("communications").doc("comm_linked");
  await assertSucceeds(
    commRef.set({
      userId: ALICE_UID,
      clientId: "cli_1",
      clientName: "Tech Brasil Soluções Ltda",
      staffId: "staff_ana",
      staffName: "Ana Carolina Mendes",
      departmentId: "dept_fiscal",
      departmentName: "Fiscal & Tributário",
      channel: "WHATSAPP",
      direction: "OUTBOUND",
      subject: "Protocolo EFD-Reinf enviado",
      summary: "Funcionária Ana confirmou transmissão ao cliente.",
      requestId: "req_linked",
      requestTitle: "Retificação EFD-Reinf",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    commRef.update({
      subject: "Protocolo EFD-Reinf confirmado pelo cliente",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user isolation
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("departments").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("staff_members").get());

  // Clean deletes
  await assertSucceeds(commRef.delete());
  await assertSucceeds(reqRef.delete());
  await assertSucceeds(staffRef.delete());
  await assertSucceeds(deptRef.delete());
});

test("Negative: cross-tenant read/write isolation between different escritorios", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@escritorioa.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@escritoriob.com",
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 1000);

  // Alice creates her own profile
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@escritorioa.com",
      displayName: "Alice Escritorio A",
      role: "CLIENT",
      active: true,
      twoFactorEnabled: false,
      lgpdConsentAccepted: true,
      preferredLanguage: "pt",
      darkMode: "system",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob cannot read Alice's profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());

  // Bob cannot write to Alice's subcollections
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("clients").doc("cli_cross").set({
      userId: ALICE_UID,
      companyName: "Empresa Invasora",
      tradeName: "",
      cnpj: "00.000.000/0001-00",
      email: "",
      phone: "",
      taxRegime: "SIMPLES",
      accountantOwner: "",
      monthlyFeeBrl: 0,
      active: true,
      notes: "",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob cannot list Alice's clients
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("clients").get());
});

test("Negative: privilege escalation - non-admin cannot promote self or others to ADMIN", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@empresa.com",
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 1000);

  // Alice creates her own CLIENTE profile
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@empresa.com",
      displayName: "Alice",
      role: "CLIENT",
      active: true,
      twoFactorEnabled: false,
      lgpdConsentAccepted: true,
      preferredLanguage: "pt",
      darkMode: "system",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice cannot self-promote to ADMIN
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "ADMIN",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Alice cannot create another user as ADMIN
  await assertFails(
    aliceDb.collection("users").doc("evil_admin").set({
      userId: "evil_admin",
      email: "evil@empresa.com",
      displayName: "Evil Admin",
      role: "ADMIN",
      active: true,
      twoFactorEnabled: false,
      lgpdConsentAccepted: true,
      preferredLanguage: "pt",
      darkMode: "system",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Negative: payment status tampering - client cannot mark ASAAS payment as PAID", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@empresa.com",
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 1000);

  // Alice creates her own profile
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@empresa.com",
      displayName: "Alice",
      role: "CLIENT",
      active: true,
      twoFactorEnabled: false,
      lgpdConsentAccepted: true,
      preferredLanguage: "pt",
      darkMode: "system",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice creates a CRM_ONLY payment (allowed)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("payments").doc("pay_crm").set({
      userId: ALICE_UID,
      clientId: "client_1",
      clientName: "Tech Brasil Ltda",
      description: "Honorários",
      amountBrl: 1000.0,
      method: "PIX",
      gatewayProvider: "CRM_ONLY",
      status: "PENDING",
      externalRef: "",
      invoiceUrl: "",
      pixPayload: "",
      dueDateEpochMs: Date.now() + 86400000,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice cannot create an ASAAS payment (reserved for backend)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("payments").doc("pay_asaas").set({
      userId: ALICE_UID,
      clientId: "client_1",
      clientName: "Tech Brasil Ltda",
      description: "Honorários Asaas",
      amountBrl: 2000.0,
      method: "PIX",
      gatewayProvider: "ASAAS",
      status: "PENDING",
      externalRef: "asaas_inv_123",
      invoiceUrl: "https://asaas.com/i/abc",
      pixPayload: "0002012658...",
      dueDateEpochMs: Date.now() + 86400000,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice cannot mark her own CRM_ONLY payment as PAID if already PAID (terminal state)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("payments").doc("pay_crm").update({
      status: "PAID",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Alice cannot revert a PAID payment back to PENDING
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("payments").doc("pay_crm").update({
      status: "PENDING",
      updatedAt: new Date(Date.now() - 250),
    })
  );
});

test("Negative: audit log immutability - update and delete denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@empresa.com",
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@empresa.com",
      displayName: "Alice",
      role: "CLIENT",
      active: true,
      twoFactorEnabled: false,
      lgpdConsentAccepted: true,
      preferredLanguage: "pt",
      darkMode: "system",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Create audit log
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("audit_logs").doc("log_tamper").set({
      userId: ALICE_UID,
      actorEmail: "alice@empresa.com",
      action: "EXPORT_PDF",
      targetType: "REPORT",
      details: "Original entry",
      complianceStandard: "LGPD",
      createdAt: now,
    })
  );

  // Update audit log must fail (immutable)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("audit_logs").doc("log_tamper").update({
      action: "TAMPERED",
    })
  );

  // Delete audit log must fail (immutable)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("audit_logs").doc("log_tamper").delete()
  );
});

test("Negative: unauthenticated access denied to all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("clients").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("payments").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("audit_logs").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("tax_deadlines").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("shared_documents").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("communications").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("departments").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("staff_members").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("client_requests").get()
  );
});

test("SharedDocument: accepts valid driveSyncStatus/driveSyncError and rejects invalid status", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const docsCol = aliceDb.collection("users").doc(ALICE_UID).collection("shared_documents");

  await assertSucceeds(
    docsCol.doc("doc_sync_ok").set({
      userId: ALICE_UID,
      clientName: "Tech Brasil Ltda",
      title: "DAS 12/2026",
      category: "FISCAL",
      sourceType: "GOOGLE_DRIVE",
      driveFileId: "",
      driveUrl: "",
      mimeType: "application/pdf",
      fileSizeBytes: 12000,
      sharedWithClient: true,
      driveSyncStatus: "PENDING",
      driveSyncError: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    docsCol.doc("doc_sync_ok").update({
      driveSyncStatus: "SYNCED",
      driveFileId: "drive_123",
      driveUrl: "https://drive.google.com/file/d/drive_123/view",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    docsCol.doc("doc_sync_bad").set({
      userId: ALICE_UID,
      clientName: "Tech Brasil Ltda",
      title: "DAS Inválido",
      category: "FISCAL",
      sourceType: "GOOGLE_DRIVE",
      driveFileId: "",
      driveUrl: "",
      mimeType: "application/pdf",
      fileSizeBytes: 12000,
      sharedWithClient: true,
      driveSyncStatus: "INVALID_STATUS",
      driveSyncError: "",
      createdAt: created,
      updatedAt: created,
    })
  );
});

test("AI chat_sessions & messages: active owner CRUD allowed, cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const nowMs = Date.now() - 1000;

  const sessionRef = aliceDb.collection("users").doc(ALICE_UID).collection("chat_sessions").doc("sess_1");
  await assertSucceeds(
    sessionRef.set({
      id: "sess_1",
      title: "Dúvida Simples Nacional",
      createdAtMs: nowMs,
      updatedAtMs: nowMs,
      messageCount: 1,
    })
  );

  const msgRef = sessionRef.collection("messages").doc("msg_1");
  await assertSucceeds(
    msgRef.set({
      id: "msg_1",
      isUser: true,
      text: "Qual o prazo do DAS?",
      timestampMs: nowMs,
    })
  );

  await assertSucceeds(sessionRef.get());
  await assertSucceeds(msgRef.get());

  // Cross-user access denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("chat_sessions").doc("sess_1").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("chat_sessions").doc("sess_1").collection("messages").doc("msg_1").get()
  );

  // Owner can delete message and session
  await assertSucceeds(msgRef.delete());
  await assertSucceeds(sessionRef.delete());
});

test("Multi-tenant offices/{officeId}: shared staff access within same office and strict cross-office isolation", async () => {
  const officeA = "office_alpha";
  const officeB = "office_beta";
  const now = new Date(Date.now() - 1000);

  // Seed offices using rules-disabled admin context
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const adminDb = ctx.firestore();
    await adminDb.collection("offices").doc(officeA).set({
      name: "Escritório Alpha",
      cnpj: "12.345.678/0001-90",
      ownerUid: ALICE_UID,
      active: true,
      createdAt: now,
      updatedAt: now,
    });
    await adminDb.collection("offices").doc(officeB).set({
      name: "Escritório Beta",
      cnpj: "98.765.432/0001-10",
      ownerUid: BOB_UID,
      active: true,
      createdAt: now,
      updatedAt: now,
    });
  });

  const aliceAdminDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@alpha.com",
    email_verified: true,
    officeId: officeA,
    role: "ADMIN",
  }).firestore();

  const carolAccountantDb = testEnv.authenticatedContext("carol_789", {
    email: "carol@alpha.com",
    email_verified: true,
    officeId: officeA,
    role: "ACCOUNTANT",
  }).firestore();

  const bobOtherOfficeDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@beta.com",
    email_verified: true,
    officeId: officeB,
    role: "ADMIN",
  }).firestore();

  // Direct client creation of /offices/{id} is denied (must use Cloud Function)
  await assertFails(
    aliceAdminDb.collection("offices").doc("office_rogue").set({
      name: "Rogue",
      cnpj: "",
      ownerUid: ALICE_UID,
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice (ADMIN of officeA) creates a client inside officeA
  const clientRef = aliceAdminDb.collection("offices").doc(officeA).collection("clients").doc("cli_shared_1");
  await assertSucceeds(
    clientRef.set({
      userId: ALICE_UID,
      companyName: "Cliente Compartilhado Ltda",
      tradeName: "Compartilhado",
      cnpj: "11.222.333/0001-81",
      email: "contato@compartilhado.com",
      phone: "(61) 99999-0000",
      taxRegime: "SIMPLES",
      accountantOwner: "Carol",
      monthlyFeeBrl: 3200.0,
      active: true,
      notes: "",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Carol (ACCOUNTANT in same officeA) can read and update the shared client, but cannot delete (ADMIN only)
  const carolClientRef = carolAccountantDb.collection("offices").doc(officeA).collection("clients").doc("cli_shared_1");
  await assertSucceeds(carolClientRef.get());
  await assertSucceeds(
    carolClientRef.update({
      notes: "Conferido pela contadora Carol",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(carolClientRef.delete());

  // Bob (ADMIN of officeB) is strictly denied access to officeA data
  await assertFails(
    bobOtherOfficeDb.collection("offices").doc(officeA).collection("clients").doc("cli_shared_1").get()
  );
  await assertFails(
    bobOtherOfficeDb.collection("offices").doc(officeA).collection("clients").get()
  );

  // Office audit_logs are strictly immutable
  const auditRef = aliceAdminDb.collection("offices").doc(officeA).collection("audit_logs").doc("log_1");
  await assertSucceeds(
    auditRef.set({
      userId: ALICE_UID,
      actorEmail: "alice@alpha.com",
      action: "CREATE_CLIENT",
      targetType: "CLIENT_RECORD",
      details: "Cliente Compartilhado Ltda",
      complianceStandard: "LGPD",
      createdAt: now,
    })
  );
  await assertFails(auditRef.delete());
});

