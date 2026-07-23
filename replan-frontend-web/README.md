# Loan Restructuring — Web Panel

React reproduction of the Flutter Web admin dashboard (`web_panel_hackathon`), rebuilt from scratch as a new React application per the migration brief. This is **not** a redesign — every screen, color, spacing value and copy string is reproduced as closely as possible from the original Flutter source and its `docs/design/*.png` mockups.

Every feature talks to the real Spring Boot backend over `VITE_API_BASE_URL` through `src/api/apiClient.js` — no component, hook, page or route is aware of the swap from the previous in-memory mock services.

## Stack

React 19 · Vite · React Router · Axios · TanStack Query · TanStack Table · Zustand · React Hook Form · Tailwind CSS v4 · Lucide React · React Hot Toast · React PDF

## Getting started

```bash
npm install
npm run dev       # start the dev server
npm run build     # production build -> dist/
npm run lint      # oxlint
```

Copy `.env.example` to `.env` and point `VITE_API_BASE_URL` at your backend (defaults to `http://localhost:8081`). Sign in with credentials issued by the backend, e.g.:

```
Email:    officer@bank.com
Password: Password123
```

## Architecture

Feature-first, mirroring the brief exactly:

```
src/
  api/            axios instance + interceptors (auth token, error mapping)
  components/     shared, cross-feature UI (TopNav, AccountMenuButton, PaginationWidget, DecisionChip)
  layouts/        DashboardLayout (TopNav + content), BareLayout (Case Details has no nav bar)
  router/         route table + ProtectedRoute guard
  store/          Zustand: auth/session state ONLY (per the brief -- no server data lives here)
  utils/          formatters, storage, typed exceptions
  constants/      enums, routes, storage keys, breakpoints, API endpoint paths

  features/
    auth/               login
    applications/       the "Cases" list (Applications page) -- also the shared cases service
                         layer that case-details and history both read from
    case-details/       the Case Review page (approve/reject/request-info)
    history/            decided-cases history
    profile/            profile & settings
```

Each feature follows `api/ -> services/ -> components/ -> hooks/ -> pages/`. Components never import a service directly -- they receive data as props from a page, and each page only ever talks to a hook (`useCases`, `useCaseDetails`, `useHistory`, `useProfile`, ...), which in turn calls a **service**. `src/features/*/services/*Service.js` documents each domain's contract; `src/features/*/services/api*Service.js` is the concrete implementation every hook imports.

### Data layer

```
ApplicationsPage -> useCases() -> apiCasesService.getCases(query) -> GET /cases
```

`apiCasesService` (in `features/applications/services/`) is shared by the Applications, Case Details and History features -- exactly mirroring how the Flutter source deliberately extended one `CasesRepository` instead of creating a parallel `HistoryRepository`. All three features import the same module, so a decision made in Case Details invalidates and refreshes both the Applications list and the History log via TanStack Query.

### State management

- **TanStack Query** owns every piece of server data: cases, case details, history, profile. It handles fetching, caching, pagination and loading/error states -- no server data is ever duplicated into a component's local state beyond what's needed for an in-progress edit (e.g. the editable "Requested Installment" field on Case Details).
- **Zustand** (`src/store/authStore.js`) holds only the logged-in employee and auth flag, per the brief.

### Networking

`src/api/apiClient.js` is a fully configured Axios instance (base URL from `VITE_API_BASE_URL`, JWT bearer-token interceptor, typed-error interceptor mapping every failure to `NetworkException` / `UnauthorizedException` / `ServerException` / `UnknownException`). Every `api*Service.js` file talks to the backend exclusively through this instance. A `401` response (other than from `/auth/login` itself) clears the local session and lets `ProtectedRoute` redirect to `/login`.
