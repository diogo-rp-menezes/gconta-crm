const { test } = require("node:test");
const assert = require("node:assert/strict");
const {
  DAY_MS,
  classifyDeadlineAlert,
  classifyPaymentAlert,
  buildFcmMessage,
} = require("./alerts");

test("classifyDeadlineAlert: triggers D5, D1, and OVERDUE once per stage and ignores FILED", () => {
  const now = 1_764_800_000_000;

  assert.equal(classifyDeadlineAlert({ status: "FILED", dueDateEpochMs: now + DAY_MS }, now), null);

  const d5 = classifyDeadlineAlert({
    obligationCode: "DAS",
    clientName: "Tech Brasil",
    status: "UPCOMING",
    dueDateEpochMs: now + 4 * DAY_MS,
    alertSent: false,
  }, now);
  assert.equal(d5.stage, "D5");
  assert.equal(d5.nextStatus, "UPCOMING");

  // Already notified at D5 -> should not repeat at D5
  assert.equal(
    classifyDeadlineAlert({
      obligationCode: "DAS",
      clientName: "Tech Brasil",
      status: "UPCOMING",
      dueDateEpochMs: now + 4 * DAY_MS,
      lastAlertStage: "D5",
    }, now),
    null
  );

  const d1 = classifyDeadlineAlert({
    obligationCode: "DCTFWeb",
    clientName: "Tech Brasil",
    status: "UPCOMING",
    dueDateEpochMs: now + 12 * 60 * 60 * 1000,
    lastAlertStage: "D5",
  }, now);
  assert.equal(d1.stage, "D1");
  assert.equal(d1.nextStatus, "URGENT");

  const overdue = classifyDeadlineAlert({
    obligationCode: "FGTS",
    clientName: "Horizonte",
    status: "URGENT",
    dueDateEpochMs: now - 3600 * 1000,
  }, now);
  assert.equal(overdue.stage, "OVERDUE");
  assert.equal(overdue.nextStatus, "OVERDUE");
});

test("classifyPaymentAlert: ignores PAID/CANCELLED and detects D1 and OVERDUE", () => {
  const now = 1_764_800_000_000;

  assert.equal(classifyPaymentAlert({ status: "PAID", dueDateEpochMs: now - DAY_MS }, now), null);
  assert.equal(classifyPaymentAlert({ status: "CANCELLED", dueDateEpochMs: now - DAY_MS }, now), null);

  const d1 = classifyPaymentAlert({
    clientName: "Vértice",
    description: "Honorários",
    status: "PENDING",
    dueDateEpochMs: now + 10 * 60 * 60 * 1000,
  }, now);
  assert.equal(d1.stage, "D1");

  const overdue = classifyPaymentAlert({
    clientName: "Vértice",
    description: "Honorários",
    status: "PENDING",
    dueDateEpochMs: now - 5 * 60 * 1000,
  }, now);
  assert.equal(overdue.stage, "OVERDUE");
  assert.equal(overdue.nextStatus, "OVERDUE");
});

test("buildFcmMessage: populates deep-link route and workspaceSubTab", () => {
  const msg = buildFcmMessage({
    token: "fcm_tok_1",
    title: "Vence amanhã",
    body: "DAS Tech Brasil",
    type: "EXPIRING_TAX_DEADLINE",
    targetId: "td_123",
    route: "workspace",
    workspaceSubTab: 1,
  });

  assert.equal(msg.token, "fcm_tok_1");
  assert.equal(msg.data.route, "workspace");
  assert.equal(msg.data.workspaceSubTab, "1");
  assert.equal(msg.data.targetId, "td_123");
});
