const VALID_OFFICE_ROLES = new Set(["ADMIN", "ACCOUNTANT", "AUDITOR", "CLIENT"]);

function resolveTenantRootPath(uid, officeId) {
  const cleanOffice = typeof officeId === "string" ? officeId.trim() : "";
  if (cleanOffice.length > 0) {
    return `offices/${cleanOffice}`;
  }
  return `users/${String(uid || "").trim()}`;
}

function normalizeOfficeSlug(name) {
  const base = String(name || "")
    .normalize("NFD")
    .replace(/[\u0300-\u036f]/g, "")
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, "_")
    .replace(/^_+|_+$/g, "")
    .slice(0, 32);
  return base || "office";
}

function isValidOfficeRole(role) {
  return typeof role === "string" && VALID_OFFICE_ROLES.has(role);
}

function buildCustomClaims(officeId, role) {
  const cleanOffice = typeof officeId === "string" ? officeId.trim() : "";
  if (!cleanOffice || !isValidOfficeRole(role)) {
    throw new Error("officeId e role válidos são obrigatórios para Custom Claims.");
  }
  return {
    officeId: cleanOffice,
    role,
  };
}

module.exports = {
  VALID_OFFICE_ROLES,
  resolveTenantRootPath,
  normalizeOfficeSlug,
  isValidOfficeRole,
  buildCustomClaims,
};
