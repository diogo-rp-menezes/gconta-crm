const { test } = require("node:test");
const assert = require("node:assert/strict");
const {
  resolveTenantRootPath,
  normalizeOfficeSlug,
  isValidOfficeRole,
  buildCustomClaims,
} = require("./tenancy");

test("resolveTenantRootPath: prefers offices/{officeId} when present and falls back to users/{uid}", () => {
  assert.equal(resolveTenantRootPath("uid_1", "gconta_df_a1b2"), "offices/gconta_df_a1b2");
  assert.equal(resolveTenantRootPath("uid_1", "  "), "users/uid_1");
  assert.equal(resolveTenantRootPath("uid_1", null), "users/uid_1");
});

test("normalizeOfficeSlug: strips accents and symbols cleanly", () => {
  assert.equal(normalizeOfficeSlug("GConta Contabilidade & Gestão Ltda."), "gconta_contabilidade_gestao_ltda");
  assert.equal(normalizeOfficeSlug("   "), "office");
});

test("buildCustomClaims: validates role and officeId", () => {
  assert.equal(isValidOfficeRole("ACCOUNTANT"), true);
  assert.equal(isValidOfficeRole("CONTADOR"), false);
  assert.deepEqual(buildCustomClaims("office_1", "ADMIN"), {
    officeId: "office_1",
    role: "ADMIN",
  });
  assert.throws(() => buildCustomClaims("", "ADMIN"));
  assert.throws(() => buildCustomClaims("office_1", "INVALID"));
});
