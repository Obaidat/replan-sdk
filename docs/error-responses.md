# Error Responses

All errors across the API share one JSON envelope shape:

```json
{
  "error": "Human-readable message"
}
```

Validation errors additionally include a `fields` map (see `400` below). There is **no** `code`/`errorCode` machine-readable field anywhere in this API — clients must match on HTTP status and, where necessary, on the exact `error` string.

Two exception-handling layers exist and are both active:
- `com.replan.common.GlobalExceptionHandler` (`@RestControllerAdvice`) — handles everything **except** the mobile package's own exceptions.
- `com.replan.mobile.exception.MobileExceptionHandler` (`@RestControllerAdvice`, `@Order(0)`) — handles the mobile package's 4 custom exceptions only. It runs first (`@Order(0)`) but only intercepts its own exception types; `ResourceNotFoundException` thrown from mobile services still falls through to the common handler.

---

## 400 Bad Request

Three distinct causes all return `400`:

**1. Bean Validation failure** (`@Valid` on a `@RequestBody` fails one or more `@NotNull`/`@NotBlank`/`@Email`/etc. constraints) — `MethodArgumentNotValidException`:
```json
{
  "error": "Validation failed",
  "fields": {
    "email": "must not be blank",
    "password": "must not be blank"
  }
}
```
The `fields` map keys are the DTO field names; values are each field's Bean Validation default (or custom `message = "..."`) text.

**2. Illegal argument** — `IllegalArgumentException` (e.g. an invalid `priority`/`status`/`decisionType` query value passed to `CaseStatus.valueOf(...)` / `DecisionType.valueOf(...)`, or `CaseService.cancelDecision` called on a case with no decision):
```json
{ "error": "Case 42 has no decision to cancel." }
```

**3. Mobile request-shape validation** (`MobileValidationException`, not covered by Bean Validation) — e.g. an unparseable `restructuringType`:
```json
{ "error": "Unsupported restructuringType: Balloon Payment" }
```

---

## 401 Unauthorized

**Employee (web) auth failures** — `BadCredentialsException`, always this fixed message regardless of whether the email doesn't exist or the password is wrong (prevents user enumeration):
```json
{ "error": "Invalid email or password" }
```
Also returned by any endpoint under `.anyRequest().authenticated()` when no valid `Authorization: Bearer <jwt>` is supplied — note this specific case is a Spring Security default `401`/`403` response, which does **not** use the `{"error": ...}` envelope (see [Security note](#note-on-jwt-failure-responses) below).

**Mobile (customer) auth failures** — `MobileUnauthenticatedException`:
```json
{ "error": "Missing X-Customer-Id header (auth stub — see MobileAuthContext)." }
```
```json
{ "error": "X-Customer-Id must be numeric." }
```
```json
{ "error": "Unknown customer." }
```
(Deliberately not `404` — avoids leaking which customer ids exist.)

---

## 403 Forbidden

**Mobile ownership violations** — `MobileForbiddenException` (IDOR guard: the resolved customer doesn't own the loan/case being requested):
```json
{ "error": "This loan does not belong to the authenticated customer." }
```
```json
{ "error": "This request does not belong to the authenticated customer." }
```

**Employee-side JWT failure**: when a request reaches `.anyRequest().authenticated()` with a token that fails validation, Spring Security's default access-denied handling returns `403` with no JSON body from this application (see note below) rather than the `{"error": ...}` shape.

---

## 404 Not Found

`ResourceNotFoundException`, used consistently across `cases`, `employee`, `mobile` (for `Loan`/`LoanCase` lookups), and `history` domains:
```json
{ "error": "Employee not found with id: 5" }
```
```json
{ "error": "Loan not found with id: 913" }
```
```json
{ "error": "Restructuring request LR-2026-000031 not found with id: null" }
```
Notes:
- `GET /cases/{id}` also 404s for a case that exists but is **not** in an active status (`APPROVED`/`REJECTED`/`CANCELLED`) — the same "not found" message pattern is used even though the row exists, since only active cases are considered addressable through this endpoint.
- A cross-case `selectedScenarioId` on `POST /cases/{id}/decision` (a scenario that exists but belongs to a different case) also 404s with the scenario-not-found message rather than a 403 — treated as "doesn't exist from this case's perspective."

---

## 409 Conflict

**Generic DB constraint violation** — `DataIntegrityViolationException` (e.g. duplicate unique key):
```json
{ "error": "The request conflicts with existing data." }
```

**Mobile state-conflict** — `MobileConflictException` (request well-formed, but the target case isn't in a state that allows the action):
```json
{ "error": "This loan is not currently eligible for restructuring (already under review or inactive)." }
```
```json
{ "error": "This request is not in a cancellable state (NEED_MORE_INFORMATION)." }
```
```json
{ "error": "This request is not currently awaiting additional information." }
```
```json
{ "error": "This application has not been decided yet (UNDER_REVIEW)." }
```

---

## 502 Bad Gateway

**AI service errors** — `AIException` without an upstream HTTP status (transport-level failure: timeout, connection refused, unreadable response):
```json
{ "error": "AI service error: Connect timed out calling POST /cases/process (5000ms) — is the AI service reachable at http://127.0.0.1:8000?" }
```
If the AI service *did* return a real HTTP status (4xx/5xx), that exact status is echoed back instead of 502, with the same message prefix:
```json
{ "error": "AI service error: 422 Unprocessable Entity from AI service" }
```

---

## 500 Internal Server Error

Catch-all for any unhandled exception — deliberately generic to avoid leaking internals:
```json
{ "error": "An unexpected error occurred" }
```

---

## Exception → HTTP status quick reference

| Exception | HTTP Status | Handler |
|---|---|---|
| `MethodArgumentNotValidException` | 400 | `GlobalExceptionHandler` |
| `IllegalArgumentException` | 400 | `GlobalExceptionHandler` |
| `MobileValidationException` | 400 | `MobileExceptionHandler` |
| `BadCredentialsException` | 401 | `GlobalExceptionHandler` |
| `MobileUnauthenticatedException` | 401 | `MobileExceptionHandler` |
| `MobileForbiddenException` | 403 | `MobileExceptionHandler` |
| `ResourceNotFoundException` | 404 | `GlobalExceptionHandler` |
| `DataIntegrityViolationException` | 409 | `GlobalExceptionHandler` |
| `MobileConflictException` | 409 | `MobileExceptionHandler` |
| `AIException` (with upstream status) | upstream status | `GlobalExceptionHandler` |
| `AIException` (no upstream status) | 502 | `GlobalExceptionHandler` |
| Any other `Exception` | 500 | `GlobalExceptionHandler` |

### Note on JWT failure responses

`JwtAuthFilter` silently swallows any token error (expired, malformed, wrong signature) and simply proceeds unauthenticated rather than throwing — the actual `401`/`403` in that case comes from Spring Security's own default entry point/access-denied handler once the request reaches an `authenticated()`-gated route with no principal set, **not** from `GlobalExceptionHandler`. That default response is Spring Security's standard body (empty or plain text depending on configuration), not the `{"error": "..."}` JSON shape documented above. Clients should treat any `401`/`403` with a non-JSON or empty body on a protected route as "missing/invalid JWT," distinct from the JSON-bodied `401`s documented above (bad login credentials, mobile header issues).
