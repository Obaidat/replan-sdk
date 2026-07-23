// Employee shape returned by POST /auth/login and shared by
// GET/PATCH /users/me — same shape in both. Mirrors Flutter's
// features/auth/models/employee_model.dart. Plain JS objects are used
// everywhere (no runtime class) — this factory just documents/normalizes
// the shape so every producer (mock or, later, real API) agrees on it.
//
// @typedef {Object} Employee
// @property {number} id
// @property {string} fullName
// @property {string} email
// @property {string} phone
// @property {string} branch
// @property {string} jobTitle
// @property {string|null} profilePhoto
// @property {string} role - Role enum value
// @property {string} createdAt - ISO date string

export function createEmployee(fields) {
  return {
    id: fields.id,
    fullName: fields.fullName,
    email: fields.email,
    phone: fields.phone,
    branch: fields.branch,
    jobTitle: fields.jobTitle,
    profilePhoto: fields.profilePhoto ?? null,
    role: fields.role,
    createdAt: fields.createdAt,
  };
}
