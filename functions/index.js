const crypto = require("node:crypto");
const { initializeApp } = require("firebase-admin/app");
const { getAuth } = require("firebase-admin/auth");
const { getFirestore, Timestamp, FieldValue } = require("firebase-admin/firestore");
const { getMessaging } = require("firebase-admin/messaging");
const { defineSecret } = require("firebase-functions/params");
const { HttpsError, onCall, onRequest } = require("firebase-functions/v2/https");
const { onSchedule } = require("firebase-functions/v2/scheduler");
const { logger } = require("firebase-functions");
const { classifyDeadlineAlert, classifyPaymentAlert, buildFcmMessage } = require("./alerts");
const {
  resolveTenantRootPath,
  normalizeOfficeSlug,
  isValidOfficeRole,
  buildCustomClaims,
} = require("./tenancy");

const ASAAS_API_KEY = defineSecret("ASAAS_API_KEY");
const ASAAS_WEBHOOK_TOKEN = defineSecret("ASAAS_WEBHOOK_TOKEN");
const APP = initializeApp();
const DATABASE_ID = "ai-studio-android-gcontacr-66472450-3967-4300-8bf2-94d86a533485";
const DB = getFirestore(APP, DATABASE_ID);
const ASAAS_BASE_URL = "https://api.asaas.com/v3";

function validId(value) {
  return typeof value === "string" && /^[A-Za-z0-9_-]{1,128}$/.test(value);
}

function billingType(method) {
  const supported = {
    PIX: "PIX",
    BOLETO: "BOLETO",
    CREDIT_CARD: "CREDIT_CARD",
  };
  return supported[method] || null;
}

function asaasErrorMessage(body) {
  const first = Array.isArray(body?.errors) ? body.errors[0]?.description : null;
  return typeof first === "string" ? first.slice(0, 220) : "Gateway recusou a cobrança.";
}

async function asaasRequest(path, { method = "GET", body } = {}) {
  const response = await fetch(`${ASAAS_BASE_URL}${path}`, {
    method,
    headers: {
      accept: "application/json",
      "content-type": "application/json",
      access_token: ASAAS_API_KEY.value(),
      "user-agent": "GContaCRM/1.0",
    },
    body: body === undefined ? undefined : JSON.stringify(body),
    signal: AbortSignal.timeout(20_000),
  });
  const json = await response.json().catch(() => ({}));
  if (!response.ok) {
    const error = new Error(asaasErrorMessage(json));
    error.httpStatus = response.status;
    throw error;
  }
  return json;
}

async function findAsaasCustomer(externalReference) {
  const result = await asaasRequest(
    `/customers?limit=100&externalReference=${encodeURIComponent(externalReference)}`
  );
  return (result.data || []).find((customer) => customer.externalReference === externalReference) || null;
}

async function findAsaasPayment(externalReference) {
  const result = await asaasRequest(
    `/payments?limit=100&externalReference=${encodeURIComponent(externalReference)}`
  );
  return (result.data || []).find((payment) => payment.externalReference === externalReference) || null;
}

async function getOrCreateAsaasCustomer(client, uid, clientId) {
  const externalReference = `gconta_${uid}_${clientId}`.slice(0, 150);
  let customer = await findAsaasCustomer(externalReference);
  if (customer) return customer;

  const cpfCnpj = String(client.cnpj || "").replace(/\D/g, "");
  if (![11, 14].includes(cpfCnpj.length)) {
    throw new HttpsError("failed-precondition", "O cadastro do cliente precisa ter CPF ou CNPJ válido.");
  }

  customer = await asaasRequest("/customers", {
    method: "POST",
    body: {
      name: String(client.companyName || "").trim(),
      cpfCnpj,
      email: String(client.email || "").trim() || undefined,
      mobilePhone: String(client.phone || "").replace(/\D/g, "") || undefined,
      externalReference,
    },
  });
  if (!customer.id) throw new Error("Asaas não retornou o identificador do pagador.");
  return customer;
}

function paymentDocumentData({ uid, profile, client, clientId, paymentId, input, externalPayment, pixPayload }) {
  return {
    userId: uid,
    clientId,
    clientName: String(client.companyName).trim().slice(0, 100),
    description: String(input.description).trim().slice(0, 200),
    amountBrl: Number(input.amountBrl),
    method: input.method,
    gatewayProvider: "ASAAS",
    status: "PENDING",
    externalRef: String(externalPayment.id).slice(0, 150),
    invoiceUrl: String(externalPayment.invoiceUrl || "").slice(0, 500),
    pixPayload: String(pixPayload || "").slice(0, 500),
    dueDateEpochMs: Number(input.dueDateEpochMs),
    createdAt: Timestamp.now(),
    updatedAt: Timestamp.now(),
    createdBy: uid,
    createdByEmail: String(profile.email || "").slice(0, 150),
    requestKey: paymentId,
  };
}

exports.asaasIntegrationStatus = onCall(
  {
    region: "us-central1",
    enforceAppCheck: process.env.FUNCTIONS_EMULATOR !== "true",
    secrets: [ASAAS_API_KEY],
  },
  async (request) => {
    const uid = request.auth?.uid;
    if (!uid) throw new HttpsError("unauthenticated", "Entre na sua conta.");
    const profile = await DB.doc(`users/${uid}`).get();
    if (!profile.exists || profile.get("active") !== true) {
      throw new HttpsError("permission-denied", "A conta está inativa ou não possui perfil autorizado.");
    }
    return {
      ready: process.env.FUNCTIONS_EMULATOR === "true" || Boolean(ASAAS_API_KEY.value()),
      mode: process.env.FUNCTIONS_EMULATOR === "true" ? "emulator" : "production",
    };
  }
);

exports.createAsaasCharge = onCall(
  {
    region: "us-central1",
    enforceAppCheck: process.env.FUNCTIONS_EMULATOR !== "true",
    secrets: [ASAAS_API_KEY],
    timeoutSeconds: 120,
    maxInstances: 10,
  },
  async (request) => {
    const uid = request.auth?.uid;
    if (!uid) throw new HttpsError("unauthenticated", "Entre na sua conta para criar cobranças.");
    if (process.env.FUNCTIONS_EMULATOR !== "true" && !request.app) {
      throw new HttpsError("failed-precondition", "A validação do aplicativo não foi concluída.");
    }

    const input = request.data || {};
    const paymentId = input.paymentId;
    const clientId = input.clientId;
    const method = input.method;
    const amountBrl = Number(input.amountBrl);
    const description = typeof input.description === "string" ? input.description.trim() : "";
    const dueDateEpochMs = Number(input.dueDateEpochMs);
    if (!validId(paymentId) || !validId(clientId)) {
      throw new HttpsError("invalid-argument", "Identificadores de cobrança ou cliente inválidos.");
    }
    if (!billingType(method)) {
      throw new HttpsError("invalid-argument", "O Asaas aceita Pix, boleto e cartão nesta integração.");
    }
    if (!Number.isFinite(amountBrl) || amountBrl <= 0 || amountBrl > 1_000_000) {
      throw new HttpsError("invalid-argument", "O valor da cobrança é inválido.");
    }
    if (description.length < 2 || description.length > 200) {
      throw new HttpsError("invalid-argument", "A descrição deve ter entre 2 e 200 caracteres.");
    }
    if (!Number.isSafeInteger(dueDateEpochMs) || dueDateEpochMs <= Date.now()) {
      throw new HttpsError("invalid-argument", "A data de vencimento precisa ser futura.");
    }

    const profileRef = DB.doc(`users/${uid}`);
    const profileSnap = await profileRef.get();
    if (!profileSnap.exists || profileSnap.get("active") !== true) {
      throw new HttpsError("permission-denied", "A conta está inativa ou não possui perfil autorizado.");
    }
    if (process.env.FUNCTIONS_EMULATOR === "true") {
      const testRole = profileSnap.get("role");
      if (!profileSnap.get("emulatorTestUser") || !["ADMIN", "ACCOUNTANT"].includes(testRole)) {
        throw new HttpsError("permission-denied", "Use o usuário de demonstração fornecido para testar cobranças locais.");
      }
    }
    const profile = profileSnap.data();
    const officeId = String(profile.officeId || "").trim();
    const tenantRoot = resolveTenantRootPath(uid, officeId);
    const paymentRef = DB.doc(`${tenantRoot}/payments/${paymentId}`);
    const attemptRef = DB.doc(`payment_attempts/${officeId || uid}_${paymentId}`);
    const clientSnap = await DB.doc(`${tenantRoot}/clients/${clientId}`).get();

    const isBootstrapAdmin = request.auth.token.email === "diretoria@gcontadf.com" &&
      request.auth.token.email_verified === true;
    if (!isBootstrapAdmin && !["ADMIN", "ACCOUNTANT"].includes(profile.role)) {
      throw new HttpsError("permission-denied", "Seu perfil não pode emitir cobranças.");
    }
    if (!clientSnap.exists || clientSnap.get("active") !== true || (!officeId && clientSnap.get("userId") !== uid)) {
      throw new HttpsError("not-found", "O cliente não está ativo neste escritório.");
    }
    const client = clientSnap.data();
    const existingPayment = await paymentRef.get();
    if (existingPayment.exists && existingPayment.get("gatewayProvider") === "ASAAS") {
      if (existingPayment.get("createdBy") !== uid) {
        throw new HttpsError("already-exists", "Já existe uma cobrança com esse identificador.");
      }
      return {
        paymentId,
        externalRef: String(existingPayment.get("externalRef") || ""),
        pixPayload: String(existingPayment.get("pixPayload") || ""),
      };
    }

    await DB.runTransaction(async (transaction) => {
      const attemptSnap = await transaction.get(attemptRef);
      if (attemptSnap.exists) {
        const state = attemptSnap.get("state");
        const leaseUntil = attemptSnap.get("leaseUntil");
        if (state === "UNKNOWN") {
          throw new HttpsError("failed-precondition", "A resposta anterior ficou inconclusiva; contate o escritório antes de tentar novamente.");
        }
        if (state === "PROCESSING" && leaseUntil?.toMillis?.() > Date.now()) {
          throw new HttpsError("aborted", "Esta cobrança já está sendo processada.");
        }
      }
      transaction.set(attemptRef, {
        uid,
        paymentId,
        state: "PROCESSING",
        leaseUntil: Timestamp.fromMillis(Date.now() + 150_000),
        updatedAt: Timestamp.now(),
      });
    });

    try {
      if (process.env.FUNCTIONS_EMULATOR === "true") {
        const localData = paymentDocumentData({
          uid,
          profile,
          client,
          clientId,
          paymentId,
          input: { ...input, amountBrl, description, dueDateEpochMs },
          externalPayment: { id: `local_${paymentId}`, invoiceUrl: "" },
          pixPayload: method === "PIX" ? `PIX-LOCAL-${paymentId}` : "",
        });
        await DB.runTransaction(async (transaction) => {
          const currentAttempt = await transaction.get(attemptRef);
          if (currentAttempt.get("state") !== "PROCESSING") {
            throw new Error("A reserva da cobrança foi alterada durante o processamento.");
          }
          transaction.set(paymentRef, localData);
          transaction.set(attemptRef, {
            uid,
            paymentId,
            state: "SUCCEEDED",
            externalPaymentId: `local_${paymentId}`,
            updatedAt: Timestamp.now(),
          });
          const auditRef = DB.collection(`${tenantRoot}/audit_logs`).doc();
          transaction.set(auditRef, {
            userId: uid,
            actorEmail: String(profile.email || "").slice(0, 150),
            action: "CREATE_LOCAL_PAYMENT",
            targetType: "PAYMENT",
            details: `Created local emulator payment ${paymentId}`.slice(0, 500),
            complianceStandard: "SECURITY",
            createdAt: Timestamp.now(),
          });
        });
        return { paymentId, externalRef: `local_${paymentId}`, pixPayload: localData.pixPayload, mode: "emulator" };
      }
      let externalPayment = await findAsaasPayment(paymentId);
      if (!externalPayment) {
        const customer = await getOrCreateAsaasCustomer(client, uid, clientId);
        const dueDate = new Date(dueDateEpochMs).toISOString().slice(0, 10);
        externalPayment = await asaasRequest("/payments", {
          method: "POST",
          body: {
            customer: customer.id,
            billingType: billingType(method),
            value: amountBrl,
            dueDate,
            description,
            externalReference: paymentId,
          },
        });
      }
      if (!externalPayment.id) throw new Error("Asaas não retornou o identificador da cobrança.");

      let pixPayload = "";
      if (method === "PIX") {
        const pix = await asaasRequest(`/payments/${encodeURIComponent(externalPayment.id)}/pixQrCode`);
        pixPayload = String(pix.payload || "");
      }

      const data = paymentDocumentData({
        uid,
        profile,
        client,
        clientId,
        paymentId,
        input: { ...input, amountBrl, description, dueDateEpochMs },
        externalPayment,
        pixPayload,
      });
      await DB.runTransaction(async (transaction) => {
        const currentAttempt = await transaction.get(attemptRef);
        if (currentAttempt.get("state") !== "PROCESSING") {
          throw new Error("A reserva da cobrança foi alterada durante o processamento.");
        }
        transaction.set(paymentRef, data);
        transaction.set(attemptRef, {
          uid,
          paymentId,
          state: "SUCCEEDED",
          externalPaymentId: externalPayment.id,
          updatedAt: Timestamp.now(),
        });
        const auditRef = DB.collection(`${tenantRoot}/audit_logs`).doc();
        transaction.set(auditRef, {
          userId: uid,
          actorEmail: String(profile.email || "").slice(0, 150),
          action: "CREATE_ASAAS_PAYMENT",
          targetType: "PAYMENT",
          details: `Created Asaas payment ${paymentId}`.slice(0, 500),
          complianceStandard: "SECURITY",
          createdAt: Timestamp.now(),
        });
      });
      return {
        paymentId,
        externalRef: String(externalPayment.id),
        pixPayload,
      };
    } catch (error) {
      const uncertain = error?.name === "AbortError" || error?.name === "TimeoutError" || !error?.httpStatus;
      await attemptRef.set({
        uid,
        paymentId,
        state: uncertain ? "UNKNOWN" : "FAILED",
        errorCode: String(error?.httpStatus || error?.code || "gateway-error").slice(0, 60),
        updatedAt: Timestamp.now(),
      }, { merge: true });
      logger.error("Asaas charge creation failed", { uid, paymentId, errorCode: error?.httpStatus || error?.code || error?.name });
      if (error instanceof HttpsError) throw error;
      throw new HttpsError("internal", "Não foi possível confirmar a criação da cobrança. Verifique o Asaas antes de tentar novamente.");
    }
  }
);

function safeTokenEquals(received, expected) {
  if (typeof received !== "string" || typeof expected !== "string") return false;
  const a = Buffer.from(received);
  const b = Buffer.from(expected);
  return a.length === b.length && crypto.timingSafeEqual(a, b);
}

function webhookPaymentStatus(event) {
  if (event === "PAYMENT_RECEIVED") return "PAID";
  if (event === "PAYMENT_OVERDUE") return "OVERDUE";
  if (["PAYMENT_DELETED", "PAYMENT_REFUNDED", "PAYMENT_CHARGEBACK_DISPUTE", "PAYMENT_CHARGEBACK_REFUNDED"].includes(event)) {
    return "CANCELLED";
  }
  return null;
}

exports.asaasWebhook = onRequest(
  {
    region: "us-central1",
    secrets: [ASAAS_WEBHOOK_TOKEN],
    maxInstances: 10,
  },
  async (request, response) => {
    if (request.method !== "POST") return response.status(405).send("Method not allowed");
    if (!safeTokenEquals(request.get("asaas-access-token"), ASAAS_WEBHOOK_TOKEN.value())) {
      return response.status(401).send("Unauthorized");
    }

    const eventId = request.body?.id;
    const eventName = request.body?.event;
    const asaasPaymentId = request.body?.payment?.id;
    if (typeof eventId !== "string" || eventId.length < 1 || eventId.length > 200) {
      return response.status(400).send("Invalid event");
    }
    const status = webhookPaymentStatus(eventName);
    const eventRef = DB.doc(`asaas_webhook_events/${crypto.createHash("sha256").update(eventId).digest("hex")}`);
    const duplicate = await eventRef.get();
    if (duplicate.exists) return response.status(200).send("Already processed");

    let paymentRef = null;
    if (status && typeof asaasPaymentId === "string") {
      const matches = await DB.collectionGroup("payments").where("externalRef", "==", asaasPaymentId).limit(2).get();
      if (matches.size > 1) {
        logger.error("Multiple local payments match one Asaas ID", { asaasPaymentId, eventId });
        return response.status(500).send("Payment mapping conflict");
      }
      paymentRef = matches.empty ? null : matches.docs[0].ref;
    }

    try {
      await DB.runTransaction(async (transaction) => {
        const currentEvent = await transaction.get(eventRef);
        if (currentEvent.exists) return;
        transaction.create(eventRef, {
          eventId,
          eventName: String(eventName || "").slice(0, 100),
          asaasPaymentId: String(asaasPaymentId || "").slice(0, 150),
          receivedAt: FieldValue.serverTimestamp(),
        });
        if (paymentRef && status) {
          const paymentSnap = await transaction.get(paymentRef);
          if (paymentSnap.exists) {
            const currentStatus = paymentSnap.get("status");
            // Ignore delayed events that would move a terminal payment backwards.
            const canApply = currentStatus !== "PAID" || status === "PAID";
            if (canApply) {
              transaction.update(paymentRef, {
                status,
                updatedAt: FieldValue.serverTimestamp(),
              });
            }
          }
        }
      });
      return response.status(200).send("Accepted");
    } catch (error) {
      logger.error("Failed to process Asaas webhook", { eventId, error: error?.message });
      return response.status(500).send("Processing failed");
    }
  }
);

async function fetchUserFcmToken(uid, cache) {
  if (!uid) return "";
  if (cache.has(uid)) return cache.get(uid);
  const snap = await DB.doc(`users/${uid}`).get();
  const token = snap.exists && snap.get("active") === true ? String(snap.get("fcmToken") || "").trim() : "";
  cache.set(uid, token);
  return token;
}

exports.dailyFiscalAndBillingAlerts = onSchedule(
  {
    schedule: "every day 08:00",
    timeZone: "America/Sao_Paulo",
    region: "us-central1",
    maxInstances: 1,
  },
  async () => {
    const nowMs = Date.now();
    const tokenCache = new Map();
    const messaging = getMessaging(APP);
    let sentCount = 0;

    const [deadlinesSnap, paymentsSnap] = await Promise.all([
      DB.collectionGroup("tax_deadlines").where("status", "in", ["UPCOMING", "URGENT", "OVERDUE"]).get(),
      DB.collectionGroup("payments").where("status", "in", ["PENDING", "OVERDUE"]).get(),
    ]);

    for (const doc of deadlinesSnap.docs) {
      const data = doc.data();
      const alert = classifyDeadlineAlert(data, nowMs);
      if (!alert) continue;

      const token = await fetchUserFcmToken(data.userId, tokenCache);
      if (token) {
        try {
          await messaging.send(
            buildFcmMessage({
              token,
              title: alert.title,
              body: alert.body,
              type: "EXPIRING_TAX_DEADLINE",
              targetId: doc.id,
              route: "workspace",
              workspaceSubTab: 1,
            })
          );
          sentCount += 1;
        } catch (err) {
          logger.warn("Failed to send deadline FCM push", { docId: doc.id, code: err?.code });
        }
      }

      await doc.ref.update({
        status: alert.nextStatus,
        alertSent: alert.stage === "D1" || alert.stage === "OVERDUE" ? true : Boolean(data.alertSent),
        lastAlertStage: alert.stage,
        updatedAt: FieldValue.serverTimestamp(),
      });
    }

    for (const doc of paymentsSnap.docs) {
      const data = doc.data();
      const alert = classifyPaymentAlert(data, nowMs);
      if (!alert) continue;

      const token = await fetchUserFcmToken(data.userId, tokenCache);
      if (token) {
        try {
          await messaging.send(
            buildFcmMessage({
              token,
              title: alert.title,
              body: alert.body,
              type: "BILLING_DUE_ALERT",
              targetId: doc.id,
              route: "payments",
              workspaceSubTab: 0,
            })
          );
          sentCount += 1;
        } catch (err) {
          logger.warn("Failed to send payment FCM push", { docId: doc.id, code: err?.code });
        }
      }

      await doc.ref.update({
        status: alert.nextStatus,
        lastAlertStage: alert.stage,
        updatedAt: FieldValue.serverTimestamp(),
      });
    }

    logger.info("dailyFiscalAndBillingAlerts completed", {
      deadlinesScanned: deadlinesSnap.size,
      paymentsScanned: paymentsSnap.size,
      sentCount,
    });
  }
);

exports.createOffice = onCall(
  {
    region: "us-central1",
    enforceAppCheck: process.env.FUNCTIONS_EMULATOR !== "true",
    maxInstances: 10,
  },
  async (request) => {
    const uid = request.auth?.uid;
    if (!uid) throw new HttpsError("unauthenticated", "Entre na sua conta para criar um escritório.");

    const name = String(request.data?.name || "").trim();
    const cnpj = String(request.data?.cnpj || "").trim().slice(0, 20);
    if (name.length < 2 || name.length > 120) {
      throw new HttpsError("invalid-argument", "O nome do escritório deve ter entre 2 e 120 caracteres.");
    }

    const userRef = DB.doc(`users/${uid}`);
    const userSnap = await userRef.get();
    if (!userSnap.exists || userSnap.get("active") !== true) {
      throw new HttpsError("permission-denied", "Perfil de usuário inativo ou inexistente.");
    }
    const existingOfficeId = String(userSnap.get("officeId") || "").trim();
    if (existingOfficeId) {
      return { officeId: existingOfficeId, role: String(userSnap.get("role") || "ADMIN") };
    }

    const suffix = crypto.randomBytes(4).toString("hex");
    const officeId = `${normalizeOfficeSlug(name)}_${suffix}`;
    const officeRef = DB.doc(`offices/${officeId}`);
    const actorEmail = String(userSnap.get("email") || request.auth.token.email || "").slice(0, 150);

    await DB.runTransaction(async (tx) => {
      tx.set(officeRef, {
        name,
        cnpj,
        ownerUid: uid,
        active: true,
        createdAt: Timestamp.now(),
        updatedAt: Timestamp.now(),
      });
      tx.update(userRef, {
        officeId,
        role: "ADMIN",
        updatedAt: Timestamp.now(),
      });
      tx.set(DB.collection(`offices/${officeId}/audit_logs`).doc(), {
        userId: uid,
        actorEmail,
        action: "CREATE_OFFICE",
        targetType: "OFFICE",
        details: `Created multi-tenant office ${name} (${officeId})`.slice(0, 500),
        complianceStandard: "SECURITY",
        createdAt: Timestamp.now(),
      });
    });

    await getAuth(APP).setCustomUserClaims(uid, buildCustomClaims(officeId, "ADMIN"));
    return { officeId, role: "ADMIN" };
  }
);

exports.assignOfficeMember = onCall(
  {
    region: "us-central1",
    enforceAppCheck: process.env.FUNCTIONS_EMULATOR !== "true",
    maxInstances: 10,
  },
  async (request) => {
    const uid = request.auth?.uid;
    if (!uid) throw new HttpsError("unauthenticated", "Entre na sua conta.");

    const targetUid = String(request.data?.targetUid || "").trim();
    const role = String(request.data?.role || "").trim().toUpperCase();
    const active = request.data?.active !== false;

    if (!validId(targetUid)) {
      throw new HttpsError("invalid-argument", "Identificador do usuário alvo inválido.");
    }
    if (!isValidOfficeRole(role)) {
      throw new HttpsError("invalid-argument", "Papel inválido. Use ADMIN, ACCOUNTANT, AUDITOR ou CLIENT.");
    }

    const [callerSnap, targetSnap] = await Promise.all([
      DB.doc(`users/${uid}`).get(),
      DB.doc(`users/${targetUid}`).get(),
    ]);
    if (!callerSnap.exists || callerSnap.get("active") !== true) {
      throw new HttpsError("permission-denied", "Conta do operador inativa.");
    }
    if (!targetSnap.exists) {
      throw new HttpsError("not-found", "Usuário alvo não encontrado.");
    }

    const officeId = String(callerSnap.get("officeId") || "").trim();
    const isBootstrapAdmin = request.auth.token.email === "diretoria@gcontadf.com" &&
      request.auth.token.email_verified === true;
    const isCallerAdmin = isBootstrapAdmin || callerSnap.get("role") === "ADMIN";
    if (!officeId || !isCallerAdmin) {
      throw new HttpsError("permission-denied", "Apenas administradores vinculados a um escritório podem gerenciar membros.");
    }

    const actorEmail = String(callerSnap.get("email") || "").slice(0, 150);
    await DB.runTransaction(async (tx) => {
      tx.update(DB.doc(`users/${targetUid}`), {
        officeId,
        role,
        active,
        updatedAt: Timestamp.now(),
      });
      tx.set(DB.collection(`offices/${officeId}/audit_logs`).doc(), {
        userId: uid,
        actorEmail,
        action: "ASSIGN_OFFICE_MEMBER",
        targetType: "USER_PROFILE",
        details: `Assigned ${targetUid} to office ${officeId} as ${role} (active=${active})`.slice(0, 500),
        complianceStandard: "SECURITY",
        createdAt: Timestamp.now(),
      });
    });

    await getAuth(APP).setCustomUserClaims(targetUid, buildCustomClaims(officeId, role));
    return { officeId, targetUid, role, active };
  }
);
