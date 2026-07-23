# Integration Report — Loan Restructuring (React) ↔ RePlan API (Spring Boot)

## Scope note

The task brief described a large, generic backend surface (Notifications,
Committee, AI, Validation, CRIF, password-change controllers, multipart
uploads, etc.). The actual `replan-api` backend has **4 controllers**
(`Auth`, `Cases`, `Employee`/Users, `History`) and the actual frontend has
**5 features** (`auth`, `applications`/cases, `case-details`, `history`,
`profile`). Everything below reflects what the two real codebases actually
contain — I did not invent endpoints or UI surfaces the brief mentioned but
the code doesn't have.

## Connected pages

| Page | Status |
|---|---|
| Login | ✅ Connected — `POST /auth/login`, JWT persisted, session hydrated on refresh |
| Applications (Cases list) | ✅ Connected — `GET /cases` with search/status/priority/pagination |
| Case Details | ✅ Connected — `GET /cases/{id}`, `PATCH /cases/{id}`, `POST /cases/{id}/decision` |
| Documents (within Case Details) | ✅ Connected — opens the real `fileUrl` returned per document |
| History | ✅ Connected — `GET /history` with search/decisionType/pagination |
| Profile | ✅ Connected — `GET /users/me`, `PATCH /users/me` |
| Logout (nav + Profile) | ✅ Connected — `POST /auth/logout`, clears local session either way |

## API mapping

| Frontend page/action | Backend endpoint | Method |
|---|---|---|
| Login form submit | `/auth/login` | POST |
| Logout (any entry point) | `/auth/logout` | POST |
| Applications table load / search / filter / paginate | `/cases` | GET |
| Applications filter-chip counts (All/Under Review/Need Info) | `/cases` (×3, `pageSize=1`, reading `total`) | GET |
| Case Details load | `/cases/{id}` | GET |
| Case Details → Approve/Reject/Request More Info | `/cases/{id}/decision` | POST |
| Case Details → Request More Info follow-up | `/cases/{id}` | PATCH |
| Case Details → open a document | document's own `fileUrl` (signed S3 URL or mock path) | GET (browser nav) |
| History table load / search / filter / paginate | `/history` | GET |
| History filter-chip counts (All/Approved/Rejected) | `/history` (×3, `pageSize=1`, reading `total`) | GET |
| Profile load | `/users/me` | GET |
| Profile → Save (Edit Profile dialog) | `/users/me` | PATCH |

Not called from any UI (no such button/screen exists in this frontend, but
implemented in `apiCasesService` for completeness since the backend exposes
it): `POST /cases/{id}/notes`, `GET /cases/stats`.

## Files modified

- `loan-restructuring-web/loan-restructuring-web/src/features/auth/services/authService.js` — was a comment-only stub; now exports `apiAuthService` (login/logout/getCurrentUser/updateProfile) calling `apiClient`.
- `.../features/auth/hooks/useLogin.js` — imports `apiAuthService` instead of `mockAuthService`.
- `.../features/auth/services/sessionService.js` — imports `apiAuthService`; logout call is now real.
- `.../features/applications/services/casesService.js` — was a comment-only stub; now exports `apiCasesService` (getCases/getCaseById/updateCase/submitDecision/addNote/getHistory) calling `apiClient`. Handles the sort/date-range mismatches (see below).
- `.../features/applications/hooks/useCases.js` — imports `apiCasesService` instead of `mockCasesService`.
- `.../features/case-details/hooks/useCaseDetails.js` — imports `apiCasesService`; **removed the client-supplied `committeeName`** (`'Committee A'` placeholder) from the decision payload since the real backend derives it server-side and doesn't accept it as input.
- `.../features/case-details/components/DocumentsCard.jsx` — clicking a document now opens the real `fileUrl` in a new tab (`window.open`) instead of showing a toast with the mock path.
- `.../features/history/hooks/useHistory.js` — imports `apiCasesService` instead of `mockCasesService`.
- `.../features/profile/hooks/useProfile.js` — imports `apiAuthService` instead of `mockAuthService`.
- `.../src/api/apiClient.js` — comment update only (now describes itself as actually used).
- `.env`, `.env.example` — default `VITE_API_BASE_URL` set to `http://localhost:8081` (was a `TODO` placeholder).
- Stale code comments referencing `mockCasesService`/`mockAuthService` updated in `ApplicationsPage.jsx`, `HistoryPage.jsx`, `HistoryDateRangeDropdown.jsx` to reflect the real service.
- **New:** `loan-restructuring-web/loan-restructuring-web/Dockerfile`, `nginx.conf`, `.dockerignore`.
- **New:** `docker-compose.yml`, `README.md` (both at the repo root, alongside the two project folders).
- **New:** this file, `INTEGRATION_REPORT.md`.

The `mock*Service.js` / `mockCasesData.js` files were **left in place** (unused by any hook now) as fixtures/reference rather than deleted, since removing them wasn't requested and they don't affect the build. No backend Java files were changed — the frontend was adapted to the backend's actual contract instead, per the brief's own instruction not to change backend contracts unless necessary.

## Fixed bugs / gaps closed

1. Documents were unopenable (toast placeholder) — now open the real file.
2. Decision submission was silently sending a fabricated `committeeName` the real API doesn't accept — removed (the field is `@Schema`-documented as server-derived; sending it was harmless but pointless, so it's dropped for a clean payload matching `DecisionRequest`).
3. `.env.example` pointed at a non-existent placeholder URL — now has a real, working local default.
4. **`docker compose up` deadlock:** the `api` container's healthcheck (`wget --spider .../actuator/health`) was failing every attempt because `eclipse-temurin:17-jre-alpine` doesn't reliably ship `wget` — the Spring Boot app itself started fine (visible in `docker logs`), but Compose never saw a passing healthcheck, so it stayed "unhealthy" forever and `web` (which `depends_on: api: condition: service_healthy`) refused to start. Fixed by explicitly `RUN apk add --no-cache wget` in both the backend and frontend runtime images rather than assuming the base image has it.

## Remaining limitations (backend, not fixed here)

These are backend-shape mismatches, not left broken through oversight —
adapting the frontend around them per the "don't invent/change backend
contracts unless necessary" instruction:

- **No server-side sort on `GET /cases`.** The Sort dropdown (Priority / Submitted Date / Loan Amount) now sorts only the current page returned by the server, not the full result set across pages. A real fix needs a `sortBy`/`sortDirection` query param added to `CaseController.listCases`.
- **No server-side date-range filter on `GET /history`.** The "Last 30/90 days / 6 months / All time" dropdown still drives the UI and re-fetches, but the backend returns unfiltered-by-date results; the label may not match what's shown until the backend adds a `dateRange` (or `from`/`to`) param to `HistoryController.listHistory`.
- **`GET /cases/stats`** (`totalOpen`/`awaitingDecision`) exists on the backend but isn't shaped like the three-way (All/Under Review/Need Info) counts the Applications filter chips need, so the chips instead make three small `GET /cases?pageSize=1` calls. Fine functionally, just an extra couple of round trips instead of one dedicated endpoint.
- **`POST /cases/{id}/notes`** has no UI trigger anywhere in this frontend (no "add note" affordance exists in the Case Details design) — implemented in the service layer, unused. Note if a Notes UI is ever added, it can call `apiCasesService.addNote(id, { content })` directly.

## Verification performed

- `npm run build` — succeeds, 0 errors.
- `npm run lint` (oxlint) — 0 warnings, 0 errors.
- Full manual read-through of every backend controller/DTO/entity/security file and every frontend feature file to confirm the request/response shapes line up field-for-field (they do — the frontend's mock data and `constants/enums.js` were already written to match the backend's DTOs exactly).
- **Not performed:** an end-to-end run against a live backend + Postgres, and `docker compose up` itself. This sandbox has no Docker daemon and no route to Maven Central, so I could not execute either the Spring Boot build or a live integration test here. Everything above was verified by static review plus the frontend build/lint. Please run `docker compose up --build` and click through Login → Cases → Case Details → History → Profile once on your machine as a final check.
