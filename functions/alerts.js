const DAY_MS = 24 * 60 * 60 * 1000;

/**
 * Classifies whether a tax deadline should trigger a proactive FCM alert.
 * Returns null if no alert is needed.
 */
function classifyDeadlineAlert(deadline, nowMs = Date.now()) {
  if (!deadline || deadline.status === "FILED") return null;
  const dueMs = Number(deadline.dueDateEpochMs || 0);
  if (!Number.isFinite(dueMs) || dueMs <= 0) return null;

  const diffMs = dueMs - nowMs;
  const daysRemaining = Math.ceil(diffMs / DAY_MS);

  if (diffMs < 0) {
    if (deadline.lastAlertStage === "OVERDUE") return null;
    return {
      stage: "OVERDUE",
      nextStatus: "OVERDUE",
      title: `Guia vencida • ${deadline.obligationCode || "Obrigação"}`,
      body: `${deadline.clientName || "Cliente"} possui guia vencida (${deadline.obligationCode || "Fiscal"}). Regularize para evitar multas.`,
    };
  }

  if (daysRemaining <= 1) {
    if (deadline.lastAlertStage === "D1" || deadline.alertSent === true) return null;
    return {
      stage: "D1",
      nextStatus: "URGENT",
      title: `Vence amanhã • ${deadline.obligationCode || "Obrigação"}`,
      body: `${deadline.clientName || "Cliente"}: ${deadline.obligationCode || "Guia"} vence em até 24h.`,
    };
  }

  if (daysRemaining <= 5) {
    if (deadline.lastAlertStage === "D5" || deadline.lastAlertStage === "D1" || deadline.alertSent === true) {
      return null;
    }
    return {
      stage: "D5",
      nextStatus: deadline.status || "UPCOMING",
      title: `Vencimento em ${daysRemaining} dias • ${deadline.obligationCode || "Obrigação"}`,
      body: `${deadline.clientName || "Cliente"}: ${deadline.obligationCode || "Guia"} vence em ${daysRemaining} dias.`,
    };
  }

  return null;
}

/**
 * Classifies whether a pending/overdue payment should trigger a billing alert.
 */
function classifyPaymentAlert(payment, nowMs = Date.now()) {
  if (!payment || payment.status === "PAID" || payment.status === "CANCELLED") return null;
  const dueMs = Number(payment.dueDateEpochMs || 0);
  if (!Number.isFinite(dueMs) || dueMs <= 0) return null;

  const diffMs = dueMs - nowMs;
  const daysRemaining = Math.ceil(diffMs / DAY_MS);

  if (diffMs < 0) {
    if (payment.lastAlertStage === "OVERDUE") return null;
    return {
      stage: "OVERDUE",
      nextStatus: "OVERDUE",
      title: `Fatura vencida • ${payment.clientName || "Cliente"}`,
      body: `Cobrança "${payment.description || "Honorários"}" está vencida. Acompanhe a baixa no CRM.`,
    };
  }

  if (daysRemaining <= 1 && payment.lastAlertStage !== "D1") {
    return {
      stage: "D1",
      nextStatus: payment.status || "PENDING",
      title: `Cobrança vence amanhã • ${payment.clientName || "Cliente"}`,
      body: `Fatura "${payment.description || "Honorários"}" vence em até 24h.`,
    };
  }

  return null;
}

function buildFcmMessage({ token, title, body, type, targetId, route, workspaceSubTab = 0 }) {
  return {
    token,
    notification: { title, body },
    data: {
      type: String(type),
      targetId: String(targetId || ""),
      route: String(route),
      workspaceSubTab: String(workspaceSubTab),
      title: String(title),
      body: String(body),
    },
  };
}

module.exports = {
  DAY_MS,
  classifyDeadlineAlert,
  classifyPaymentAlert,
  buildFcmMessage,
};
