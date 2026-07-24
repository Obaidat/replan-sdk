# RePlan API Documentation

RePlan ("Loan Restructuring Decision Support System") is a Spring Boot (Java 17, Postgres) backend serving two client applications:

- A **React web dashboard** for bank employees — case review, committee decisions, and history.
- A **Flutter mobile app** for customers — viewing loans/accounts and self-submitting restructuring requests. (No Flutter source tree exists in this repository; classification of mobile-facing endpoints is based on the backend's dedicated `com.replan.mobile` package and explicit code comments — see [mobile-api.md](mobile-api.md).)

**Base URL:** `http://localhost:8081` (docker-compose `api` service; see the repo root [README.md](../README.md) for running the stack). No global context path.

**OpenAPI/Swagger:** the backend also self-hosts live interactive docs at `/swagger-ui.html` and raw spec JSON at `/v3/api-docs` (both public, no auth required) — those reflect the exact live code at any time; the files in this `docs/` folder are the authored/annotated reference. See also [openapi.yaml](openapi.yaml) for a hand-maintained static spec.

---

## How this documentation is organized

| File | Contents |
|---|---|
| [authentication.md](authentication.md) | Employee JWT login/logout, the mobile `X-Customer-Id` auth stub, JWT claims/expiry, roles, seeded demo credentials. |
| [mobile-api.md](mobile-api.md) | The 7 Flutter-facing endpoints: Home dashboard, Loan details, Submit/Track/Cancel restructuring request, Additional information, Result. |
| [web-api.md](web-api.md) | The 16 React-facing endpoints: Employee profile, Case management, Committee decisions, Notes, History, and the AI evaluation endpoint (flagged as unconfirmed consumer). |
| [common-models.md](common-models.md) | Every DTO (request/response), the pagination envelope, and every enum with exact values. |
| [error-responses.md](error-responses.md) | The shared `{"error": "..."}` envelope, every exception → HTTP status mapping, and real example messages. |
| [openapi.yaml](openapi.yaml) | Static OpenAPI 3.0 spec covering the endpoints above (hand-authored companion to the backend's live `/v3/api-docs`). |

---

## Sequence (reading order)

1. **Authentication** — [authentication.md](authentication.md)
2. **Users** (employee profile) — [web-api.md § Users](web-api.md#users-employee-profile)
3. **Customers / Loans** — modeled only as read-context inside Case/Mobile responses; no standalone customer or loan CRUD endpoints exist in this API.
4. **Restructuring Requests** — [mobile-api.md § Restructuring Requests](mobile-api.md#restructuring-requests) (customer-submitted) and [web-api.md § Cases](web-api.md#cases-case-management--dashboard) (officer-submitted, same underlying model).
5. **Documents** — read-only, embedded in `CaseDetailResponse.documents` ([common-models.md](common-models.md#case-management-dtos)); no upload endpoint exists anywhere in this backend.
6. **AI** — [web-api.md § AI Evaluation](web-api.md#ai-evaluation-shared--needs-verification).
7. **Validation** — see per-endpoint "Validation Rules" sections plus the DTO tables in [common-models.md](common-models.md).
8. **CRIF** — no live CRIF integration exists; see the note in [web-api.md](web-api.md#ai-evaluation-shared--needs-verification).
9. **Committee / Final Decision** — [web-api.md § Cases](web-api.md#post-casesiddecision--committee-review--final-decision).
10. **Notifications** — no notification endpoints exist in this backend (not implemented).
11. **Reports** — no dedicated reporting endpoints exist beyond `GET /cases/stats` and `GET /history`.
12. **Administration** — no admin-role endpoints exist; there is no `ADMIN` role in this system (only `OFFICER` and `COMMITTEE_HEAD`), and no employee-management CRUD (create/deactivate/list other employees) — `EmployeeController` is strictly self-service (`/users/me`).

---

## Final Summary

| Module | Number of APIs | Flutter | React | Shared |
|---|---|---|---|---|
| Authentication | 2 | 0 | 2 | 0 |
| Users (Employee Profile) | 2 | 0 | 2 | 0 |
| Cases (Management / Committee / Decision / Notes) | 11 | 0 | 11 | 0 |
| History | 1 | 0 | 1 | 0 |
| AI Evaluation | 1 | 0 | 0 | 1 *(needs verification — no confirmed caller)* |
| Mobile (Home / Loans / Restructuring Requests) | 7 | 7 | 0 | 0 |
| **Total** | **24** | **7** | **16** | **1** |

*(Cases' 11 routes: `GET /cases/stats`, `GET /cases`, `GET /cases/{id}`, `POST /cases`, `PATCH /cases/{id}`, `POST /cases/{id}/decision`, `DELETE /cases/{id}/decision`, `POST /cases/{id}/notes`, `GET /cases/{id}/notes`, `PUT /cases/{id}/notes/{noteId}`, `DELETE /cases/{id}/notes/{noteId}`. Full per-route detail in [web-api.md](web-api.md).)*

---

## Key facts every integrator should know before writing a client

1. **Two unrelated auth systems.** Employee auth is real JWT. Customer/mobile "auth" is an unverified `X-Customer-Id` header — see [authentication.md](authentication.md).
2. **No role-based authorization anywhere.** Every employee endpoint accepts any authenticated employee regardless of `OFFICER`/`COMMITTEE_HEAD` role. `committeeName` on a decision is the only role-sensitive behavior (display-only).
3. **Error envelope is uniform**: `{"error": "..."}`, plus a `fields` map for validation errors. See [error-responses.md](error-responses.md).
4. **Pagination is 1-based** in both the request (`page` query param) and the response (`PagedResponse.page`), even though Spring Data's underlying `Pageable` is 0-based internally.
5. **No file upload endpoints exist** anywhere in this backend — documents are read-only, pre-existing, and resolved to (possibly mock) URLs at read time.
6. **No CRIF or third-party credit-bureau integration exists** — "CRIF" is only a document category label.
7. **The AI evaluation endpoint (`POST /ai/process`) has no confirmed caller** in this codebase — treat integration with it as unverified until confirmed with the team.
8. **A mobile restructuring request and a web-created case are the same underlying entity** (`LoanCase`) — one workflow serves both apps.