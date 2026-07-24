# Authentication

RePlan has **two separate, asymmetric auth mechanisms** — this is the single most important thing to understand before integrating either client:

| | Employee (React web dashboard) | Customer (Flutter mobile app) |
|---|---|---|
| Mechanism | Real JWT (HS256), issued by `POST /auth/login` | **Stub only** — an `X-Customer-Id` request header, no token, no password |
| Enforced at | Spring Security filter chain (`SecurityConfig` + `JwtAuthFilter`) | Application layer only (`MobileAuthContext`); the routes are `permitAll()` at the Spring Security layer |
| Identity source | `Employee` entity (email + BCrypt password) | `Customer` entity, looked up directly by id from the header — **no password, no verification of identity at all** |

The mobile "auth" is explicitly a placeholder, called out in a code comment in `SecurityConfig`:

> Mobile (Flutter) endpoints: customer auth doesn't exist yet (only Employee/JWT auth does). These are deliberately open at the Spring Security layer and instead enforce their own stub check at the application layer (an `X-Customer-Id` header). Replace this `permitAll` with real customer-JWT authorization once that auth exists.

Do not treat `X-Customer-Id` as a security boundary — it is trivially spoofable (any caller can set any customer id and read/act on that customer's data). It exists only so the mobile endpoints have *some* notion of "current customer" to build against.

---

## Employee Authentication (JWT)

### `POST /auth/login`

#### Purpose
Authenticates an employee (bank officer or committee head) by email + password and issues a signed JWT used for all subsequent employee-facing requests.

#### Authentication
Public — no token required. This is the only endpoint under `.permitAll()` in the employee-facing auth surface.

#### Request Headers
```
Content-Type: application/json
```

#### Path Parameters
None.

#### Query Parameters
None.

#### Request Body

```json
{
  "email": "sara.masri@bankjo.com",
  "password": "password123"
}
```

| Field | Type | Required | Validation | Description |
|---|---|---|---|---|
| `email` | `String` | Yes | `@Email`, `@NotBlank` | Employee login email. |
| `password` | `String` | Yes | `@NotBlank` | Plaintext password. |

#### Successful Response

**200 OK**

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJzYXJhLm1hc3JpQGJhbmtqby5jb20iLCJlbXBsb3llZUlkIjoxLCJpYXQiOjE3NzE5MjAwMDAsImV4cCI6MTc3MjAwNjQwMH0.abc123signature",
  "employee": {
    "id": 1,
    "fullName": "Sara Masri",
    "email": "sara.masri@bankjo.com",
    "phone": "+962 79 123 4567",
    "branch": "Amman Main Branch",
    "jobTitle": "Senior Credit Officer",
    "profilePhoto": null,
    "role": "OFFICER",
    "createdAt": "2026-01-10T09:00:00"
  }
}
```

| Field | Type | Description |
|---|---|---|
| `token` | `String` | JWT to send as `Authorization: Bearer <token>` on every subsequent request. |
| `employee.id` | `Long` | Employee id. |
| `employee.fullName` | `String` | |
| `employee.email` | `String` | |
| `employee.phone` | `String` \| `null` | |
| `employee.branch` | `String` \| `null` | |
| `employee.jobTitle` | `String` \| `null` | |
| `employee.profilePhoto` | `String` \| `null` | |
| `employee.role` | `String` | `OFFICER` or `COMMITTEE_HEAD`. |
| `employee.createdAt` | `String` (ISO date-time) | |

#### Error Responses

**400 Bad Request** — missing/blank/malformed email or password:
```json
{
  "error": "Validation failed",
  "fields": {
    "email": "must not be blank",
    "password": "must not be blank"
  }
}
```

**401 Unauthorized** — no matching employee, or wrong password (identical message for both, deliberately, to avoid revealing whether the email exists):
```json
{ "error": "Invalid email or password" }
```

See [error-responses.md](error-responses.md) for the full envelope reference.

#### Validation Rules
- `email`: `@Email` (well-formed address), `@NotBlank`.
- `password`: `@NotBlank`.

#### Business Rules
- Lookup is by `Employee.email` (unique). If no employee matches → `401` with the generic message.
- Password is compared with `PasswordEncoder.matches(rawPassword, storedHash)` using `BCryptPasswordEncoder` — mismatch → same generic `401`.
- On success, a JWT is generated with:
  - `sub` (subject) = employee email
  - custom claim `employeeId` = employee's numeric id
  - `iat` = issue time
  - `exp` = issue time + `app.jwt.expiration-ms` (**24 hours** by default, `86400000` ms)
  - Signed with HMAC-SHA (key from `app.jwt.secret`, right-padded to 256 bits if the configured secret is shorter).
- Logout does not revoke or blacklist the token — see below.

#### Security
- `PasswordEncoder`: `BCryptPasswordEncoder` (default strength).
- No lockout/rate-limiting logic exists in this endpoint (repeated wrong-password attempts are not throttled anywhere in the codebase reviewed).

---

### `POST /auth/logout`

#### Purpose
Ends the client-side session. **This is stateless** — the server does not track sessions or maintain a token blacklist, so it does not actually invalidate the JWT; the client is simply expected to discard the token.

#### Authentication
JWT Required (falls under `.anyRequest().authenticated()` — not explicitly `permitAll()`, so a valid `Authorization: Bearer <token>` must still be presented even though the handler does nothing with it).

#### Request Headers
```
Authorization: Bearer <token>
```

#### Path / Query Parameters
None.

#### Request Body
None.

#### Successful Response

**200 OK**
```json
{ "message": "Logged out successfully" }
```

| Field | Type | Description |
|---|---|---|
| `message` | `String` | Always the fixed string `"Logged out successfully"`. |

#### Error Responses
- **401/403** if no valid bearer token is presented (Spring Security default handling — see [error-responses.md](error-responses.md#note-on-jwt-failure-responses)).

#### Business Rules
- No server-side state changes. If you need real token revocation, it does not exist in this codebase — the client must simply delete its stored token.

#### Security
JWT Required. No role restriction.

---

## Customer Authentication (Mobile Stub)

There is **no login endpoint** for customers. Every mobile controller instead reads an `X-Customer-Id` header directly:

```
X-Customer-Id: 7
```

Resolution logic (`com.replan.mobile.auth.MobileAuthContext.requireCustomer`):
1. Header missing or blank → `401`, `{"error": "Missing X-Customer-Id header (auth stub — see MobileAuthContext)."}`
2. Header not parseable as a `long` → `401`, `{"error": "X-Customer-Id must be numeric."}`
3. No `Customer` row with that id → `401`, `{"error": "Unknown customer."}` (intentionally not `404`, to avoid leaking which customer ids exist).
4. Otherwise, the resolved `Customer` entity is used for all downstream ownership checks (loan/case must belong to this customer, or the service throws `403 MobileForbiddenException`).

At the Spring Security layer, all mobile routes (`/home/dashboard`, `/loans/**`, `/requestRestructure`, `/trackRestructureRequest`, `/cancelRestructure`, `/additionalInformation`, `/restructureRequests/**`) are `permitAll()` — the `X-Customer-Id` check is the **only** gate, and it is not cryptographically verified in any way. Treat this as a development stub, not production-grade authentication.

---

## JWT Reference

| Property | Value |
|---|---|
| Algorithm | HMAC-SHA (HS256), via `io.jsonwebtoken` (`jjwt`) |
| Header format | `Authorization: Bearer <token>` |
| Claims | `sub` (email), `employeeId` (Long), `iat`, `exp` |
| Expiry | 24 hours (`app.jwt.expiration-ms=86400000`), configurable |
| Secret | `app.jwt.secret` — dev default is a placeholder string; **must** be set via `JWT_SECRET` env var in production (no default in `application-prod.properties`) |
| Signing key | Secret bytes, zero-padded to 32 bytes (256 bits) minimum |
| Validation | Signature check (implicit in parse) + expiry check + subject-matches-loaded-user check |
| Revocation | None — logout is a no-op server-side |

### Roles / Authorities
Employee JWTs carry a single Spring Security authority derived from the `Employee.role` column: `ROLE_OFFICER` or `ROLE_COMMITTEE_HEAD`. **No endpoint in this codebase currently checks these roles/authorities** (no `@PreAuthorize`, `@Secured`, or `hasRole(...)` usage anywhere) — any authenticated employee, regardless of role, can call every employee-facing endpoint (`/users/**`, `/cases/**`, `/history`, `/ai/process`). The only place `role` affects behavior is display-only: `committeeName` on a `Decision` is populated only when the deciding employee's role is `COMMITTEE_HEAD`.

### Seeded Demo Credentials

`DataLoader` seeds three employees on first boot (idempotent — skipped if the `employee` table is non-empty). All three share the password **`password123`**:

| Full Name | Email | Branch | Role |
|---|---|---|---|
| Sara Masri | `sara.masri@bankjo.com` | Amman Main Branch | `OFFICER` |
| Omar Freij | `omar.freij@bankjo.com` | Zarqa Branch | `OFFICER` |
| Dana Hijazi | `dana.hijazi@bankjo.com` | Amman Main Branch | `COMMITTEE_HEAD` |

### Public (unauthenticated) routes
```
POST /auth/login
GET  /actuator/health, /actuator/health/**
GET  /v3/api-docs/**, /swagger-ui/**, /swagger-ui.html
```
plus all mobile routes (protected only by the `X-Customer-Id` stub, as above).

### CORS
All origins (`*`), all headers, methods `GET, POST, PUT, PATCH, DELETE, OPTIONS`, credentials allowed. CSRF is disabled (stateless JWT API, no cookies involved).
