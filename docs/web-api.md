# React Web APIs

These endpoints back the internal employee-facing web dashboard (case review, committee decisions, history). All are confirmed **used by React** by cross-referencing `replan-frontend-web/src/constants/apiEndpoints.js` and the service files under `src/features/*/services/apiCasesService.js` / `apiAuthService.js`, except `POST /ai/process`, which is not currently called from any frontend code in this repository (flagged below).

Employee login/logout (`POST /auth/login`, `POST /auth/logout`) are documented in [authentication.md](authentication.md) since they're shared conceptually with the auth system as a whole, but are also React-only in practice (there is no employee-facing consumer other than the web dashboard).

All endpoints below require a valid employee JWT (`Authorization: Bearer <token>`) except where noted — **no endpoint in this file enforces role-based access control**; any authenticated employee (`OFFICER` or `COMMITTEE_HEAD`) can call every one of them. See [authentication.md](authentication.md#roles--authorities) for why.

---

## Users (Employee Profile)

### `GET /users/me`

#### Purpose
Returns the authenticated employee's own profile.

#### Authentication
Employee (JWT Required). No role restriction.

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
{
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
```
See [`EmployeeResponse`](common-models.md#employee--users-dtos).

#### Error Responses
- **401/403** — missing/invalid JWT.
- **404 Not Found** — should not normally occur (the JWT subject always corresponds to an existing employee at issuance time), but if the employee row was deleted after token issuance: `{ "error": "Employee not found with email sara.masri@bankjo.com" }`.

#### Business Rules
Identity is taken from the JWT's `sub` claim (email) via `@AuthenticationPrincipal` — there is no path/query parameter for employee id, so an employee can only ever fetch their own profile through this endpoint.

#### Security
JWT Required. No role restriction. Self-scoped only.

---

### `PATCH /users/me`

#### Purpose
Partially updates the authenticated employee's own profile.

#### Authentication
Employee (JWT Required).

#### Request Headers
```
Authorization: Bearer <token>
Content-Type: application/json
```

#### Path / Query Parameters
None.

#### Request Body

```json
{
  "phone": "+962 79 999 8888",
  "jobTitle": "Lead Credit Officer"
}
```

| Field | Type | Required | Validation | Description |
|---|---|---|---|---|
| `fullName` | `String` | No | none | Omit/`null` to leave unchanged. |
| `phone` | `String` | No | none | Omit/`null` to leave unchanged. |
| `branch` | `String` | No | none | Omit/`null` to leave unchanged. |
| `jobTitle` | `String` | No | none | Omit/`null` to leave unchanged. |
| `profilePhoto` | `String` | No | none | Omit/`null` to leave unchanged. |

**Important:** this DTO has **no `@Valid`/Bean Validation annotations at all** — you can send an empty `{}` body and it's a no-op 200, not a 400. `email`, `password`, and `role` are not present on this DTO and cannot be changed via this endpoint.

#### Successful Response

**200 OK** — full updated profile, same shape as `GET /users/me`:
```json
{
  "id": 1,
  "fullName": "Sara Masri",
  "email": "sara.masri@bankjo.com",
  "phone": "+962 79 999 8888",
  "branch": "Amman Main Branch",
  "jobTitle": "Lead Credit Officer",
  "profilePhoto": null,
  "role": "OFFICER",
  "createdAt": "2026-01-10T09:00:00"
}
```

#### Error Responses
- **401/403** — missing/invalid JWT.
- **404 Not Found** — employee not found (see above).

#### Validation Rules
None — every field is optional and unvalidated; "don't change" is signaled by omitting the field or sending `null`.

#### Business Rules
Only non-null fields on the request are applied to the entity; everything else is left as-is, then saved.

#### Security
JWT Required. Self-scoped only — there's no way to update another employee's profile through this endpoint.

---

## Cases (Case Management / Dashboard)

### `GET /cases/stats`

#### Purpose
Returns the two counters shown on the Cases dashboard header (open case count, cases awaiting a decision).

#### Authentication
Employee (JWT Required).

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
{
  "totalOpen": 18,
  "awaitingDecision": 11
}
```
See [`CaseStatsResponse`](common-models.md#case-management-dtos).

#### Error Responses
- **401/403** — missing/invalid JWT.

#### Business Rules
- `totalOpen` = count of cases with status in `SUBMITTED`, `UNDER_REVIEW`, `NEED_MORE_INFORMATION`.
- `awaitingDecision` = count of those same active cases that have **no** `Decision` row yet — a case that already went through one review round (e.g. was marked `NEED_MORE_INFORMATION` and has a `Decision`) is deliberately excluded from this count even though it's still technically "active."

---

### `GET /cases`

#### Purpose
Paginated, filterable, sortable list of active cases for the Cases dashboard table.

#### Authentication
Employee (JWT Required).

#### Request Headers
```
Authorization: Bearer <token>
```

#### Path Parameters
None.

#### Query Parameters

| Parameter | Type | Required | Description |
|---|---|---|---|
| `search` | `String` | No | Case-insensitive substring match against customer full name or application number. |
| `priority` | `String` | No | One of `LOW`, `MEDIUM`, `HIGH`. Invalid value → `400`. |
| `status` | `String` | No | One of `SUBMITTED`, `UNDER_REVIEW`, `NEED_MORE_INFORMATION` (only active statuses are ever returned regardless). Invalid value → `400`. |
| `sortBy` | `String` | No | One of `priority` (default), `submittedDate`, `loanAmount`. Unknown values silently fall back to `priority`. |
| `sortDescending` | `Boolean` | No | `false` → ascending; anything else (including omitted) → descending (default). |
| `page` | `int` | No | 1-based page number. Default `1`. |
| `pageSize` | `int` | No | Default `10`. |

Example request:
```
GET /cases?search=Ahmad&priority=HIGH&sortBy=submittedDate&sortDescending=true&page=1&pageSize=10
```

#### Request Body
None.

#### Successful Response

**200 OK**
```json
{
  "items": [
    {
      "id": 42,
      "applicationNumber": "APP-2026-000042",
      "customerName": "Ahmad Obaidat",
      "accountNumber": "JO71ARAB1000000000123456789",
      "status": "UNDER_REVIEW",
      "priority": "HIGH",
      "loanType": "PERSONAL",
      "restructuringType": "EASY_PAY",
      "remainingBalance": 8450.00,
      "requestedInstallment": 260.00,
      "createdAt": "2026-07-20T11:00:00",
      "updatedAt": "2026-07-22T09:30:00"
    }
  ],
  "total": 18,
  "page": 1,
  "pageSize": 10,
  "totalPages": 2
}
```
See [`PagedResponse`](common-models.md#shared-envelope-models) wrapping [`CaseListItemResponse`](common-models.md#case-management-dtos).

#### Error Responses
- **400 Bad Request** — invalid `priority`/`status` enum value:
  ```json
  { "error": "No enum constant com.replan.cases.enums.CasePriority.URGENT" }
  ```
  *(exact message text comes from the JVM's `IllegalArgumentException` for `Enum.valueOf`, wrapped by `GlobalExceptionHandler.handleIllegalArg`.)*
- **401/403** — missing/invalid JWT.

#### Pagination
1-based paging via `page`/`pageSize` query params (converted internally to Spring Data's 0-based `PageRequest.of(page - 1, pageSize)`). Response envelope is [`PagedResponse`](common-models.md#shared-envelope-models) with a 1-based `page` field.

#### Business Rules
- Only cases with status in `SUBMITTED`, `UNDER_REVIEW`, `NEED_MORE_INFORMATION` are ever returned — this is enforced server-side, not by the `status` filter (the `status` filter can only narrow *within* that active set).
- `sortBy=priority` uses a custom `HIGH > MEDIUM > LOW` ranking (not alphabetical).
- Every sort falls back to `createdAt DESC` as a final tiebreaker.

---

### `GET /cases/{id}`

#### Purpose
Returns full case detail for the case review screen: customer, loan, restructuring order, exactly 3 documents, exactly 3 AI-generated restructuring scenarios, all notes, and any existing decision.

#### Authentication
Employee (JWT Required).

#### Request Headers
```
Authorization: Bearer <token>
```

#### Path Parameters

| Parameter | Type | Required | Description |
|---|---|---|---|
| `id` | `Long` | Yes | Case id. |

#### Query Parameters
None.

#### Request Body
None.

#### Successful Response

**200 OK**
```json
{
  "id": 42,
  "applicationNumber": "APP-2026-000042",
  "status": "UNDER_REVIEW",
  "priority": "HIGH",
  "createdAt": "2026-07-20T11:00:00",
  "updatedAt": "2026-07-22T09:30:00",
  "customerId": 15,
  "customerName": "Ahmad Obaidat",
  "customerNationalId": "9876543210",
  "customerBirthDate": "1988-04-12",
  "customerEmployer": "Jordan Ahli Bank",
  "customerMonthlySalary": 1200.50,
  "customerNetSalary": 980.00,
  "customerEmail": "ahmad.obaidat@example.com",
  "customerPhone": "+962 79 555 1212",
  "loanId": 913,
  "accountNumber": "JO71ARAB1000000000123456789",
  "loanType": "PERSONAL",
  "originalAmount": 12000.00,
  "remainingBalance": 8450.00,
  "currentInstallment": 375.00,
  "interestRate": 6.50,
  "termMonths": 36,
  "loanStartDate": "2024-03-01",
  "loanMaturityDate": "2027-03-01",
  "loanStatus": "ACTIVE",
  "assignedOfficerId": 1,
  "assignedOfficerName": "Sara Masri",
  "restructuringOrder": {
    "requestedInstallment": 260.00,
    "currentTermMonths": 36,
    "requestedTermMonths": 48,
    "restructureType": "EASY_PAY",
    "hardshipType": "SALARY_REDUCTION",
    "reasonText": "Reduced income after job change; requesting a lower monthly installment."
  },
  "documents": [
    { "id": 501, "name": "Salary Statement", "status": "VERIFIED", "fileUrl": "https://replan-docs.s3.eu-central-1.amazonaws.com/cases/APP-2026-000042/salary-statement.pdf?X-Amz-..." },
    { "id": 502, "name": "Supporting Document", "status": "PENDING", "fileUrl": "/cases/APP-2026-000042/supporting-document.pdf" },
    { "id": 503, "name": "CRIF Document", "status": "PENDING", "fileUrl": "/cases/APP-2026-000042/crif-document.pdf" }
  ],
  "restructuringScenarios": [
    { "id": 1, "name": "Extended Term", "monthlyInstallment": 260.00, "loanDurationMonths": 48, "loanEndDate": "2030-07-01", "totalInterest": 1580.00, "totalPayment": 14030.00, "feasible": true, "notes": "Recommended: lowest payment shock relative to net salary." },
    { "id": 2, "name": "Balanced Plan", "monthlyInstallment": 310.00, "loanDurationMonths": 40, "loanEndDate": "2029-11-01", "totalInterest": 1290.00, "totalPayment": 13740.00, "feasible": true, "notes": null },
    { "id": 3, "name": "Minimal Extension", "monthlyInstallment": 350.00, "loanDurationMonths": 30, "loanEndDate": "2029-01-01", "totalInterest": 980.00, "totalPayment": 13430.00, "feasible": false, "notes": "Installment still exceeds 35% of net salary." }
  ],
  "notes": [
    { "id": 9001, "content": "Documents received, starting review.", "authorName": "Sara Masri", "authorId": 1, "createdAt": "2026-07-21T08:00:00", "updatedAt": null, "edited": false }
  ],
  "decision": null
}
```
Field-by-field reference: [`CaseDetailResponse`](common-models.md#case-management-dtos).

#### Error Responses
- **401/403** — missing/invalid JWT.
- **404 Not Found** — case doesn't exist, **or** exists but is not in an active status (`APPROVED`/`REJECTED`/`CANCELLED` cases 404 here — use `GET /history` to view decided cases):
  ```json
  { "error": "Case not found with id: 42" }
  ```

#### Business Rules
- `documents` is always exactly 3 items (Salary Statement, Supporting Document, CRIF Document — CRIF here is purely a document-category label, **not** a live CRIF credit-bureau integration; see [ai note](#ai-evaluation-shared--needs-verification) below).
- `restructuringScenarios` is always exactly 3, generated by the AI evaluation pipeline (see `POST /ai/process`), one of which is implicitly "recommended" via its `notes`/ordering (no explicit `recommended: true` flag exists on the DTO — the recommendation is conveyed only in free-text `notes`).
- `restructuringOrder` is `null` only if the case predates the auto-seeding logic (should not occur for cases created via this API).

---

### `POST /cases`

#### Purpose
Manually opens a new case (used when an officer initiates a restructuring review on behalf of a customer, as opposed to the customer self-submitting via mobile).

#### Authentication
Employee (JWT Required).

#### Request Headers
```
Authorization: Bearer <token>
Content-Type: application/json
```

#### Path / Query Parameters
None.

#### Request Body

```json
{
  "customerId": 15,
  "loanId": 913,
  "assignedOfficerId": 1,
  "status": "SUBMITTED",
  "priority": "MEDIUM",
  "restructuringType": "EASY_PAY"
}
```

| Field | Type | Required | Validation | Description |
|---|---|---|---|---|
| `customerId` | `Long` | Yes | `@NotNull` | Must reference an existing customer, else `404`. |
| `loanId` | `Long` | Yes | `@NotNull` | Must reference an existing loan, else `404`. |
| `assignedOfficerId` | `Long` | No | none | Must reference an existing employee if provided, else `404`. |
| `status` | `CaseStatus` | Yes | `@NotNull` | Initial status (typically `SUBMITTED`). |
| `priority` | `CasePriority` | Yes | `@NotNull` | Initial priority. |
| `restructuringType` | `RestructuringType` | No | none | `FAST_PAY` or `EASY_PAY`. |

#### Successful Response

**200 OK** — full `CaseDetailResponse`, same shape as `GET /cases/{id}` (see above), for the newly created case.

#### Error Responses
- **400 Bad Request** — validation failure (missing `customerId`/`loanId`/`status`/`priority`):
  ```json
  {
    "error": "Validation failed",
    "fields": { "customerId": "must not be null" }
  }
  ```
- **404 Not Found** — customer, loan, or (if provided) officer id not found:
  ```json
  { "error": "Customer not found with id: 15" }
  ```
- **401/403** — missing/invalid JWT.

#### Validation Rules
`@NotNull` on `customerId`, `loanId`, `status`, `priority`.

#### Business Rules
- Application number format: `APP-{year}-{6-digit id}`, generated in two steps (a temporary placeholder is saved first to get an auto-generated id, then the real number is written back) since the id-generation strategy is `IDENTITY`.
- A `RestructuringOrder` is auto-seeded from the loan's current values if one doesn't already exist, with `hardshipType = OTHER` and a generic `reasonText` noting the case was opened manually (optionally including the assigned officer's name) — this exists so `POST /cases/{id}/decision` always has a target to persist the installment against.

---

### `PATCH /cases/{id}`

#### Purpose
Updates a case's status and/or priority (e.g. manually escalating priority, or moving status without going through the full decision flow).

#### Authentication
Employee (JWT Required).

#### Request Headers
```
Authorization: Bearer <token>
Content-Type: application/json
```

#### Path Parameters

| Parameter | Type | Required | Description |
|---|---|---|---|
| `id` | `Long` | Yes | Case id. |

#### Query Parameters
None.

#### Request Body

```json
{ "priority": "HIGH" }
```

| Field | Type | Required | Validation | Description |
|---|---|---|---|---|
| `status` | `CaseStatus` | No | none | Omit/`null` to leave unchanged. |
| `priority` | `CasePriority` | No | none | Omit/`null` to leave unchanged. |

**No `@Valid`/validation annotations on this DTO at all** — both fields are optional with null-means-unchanged semantics, and there is no state-machine enforcement here (unlike the mobile cancel/decision flows) — you can, for instance, PATCH a case's status directly to `APPROVED` without going through `POST /cases/{id}/decision`, bypassing the usual decision-recording flow. Use with care.

#### Successful Response

**200 OK** — full updated `CaseDetailResponse`.

#### Error Responses
- **401/403** — missing/invalid JWT.
- **404 Not Found** — case not found.

#### Business Rules
Only non-null fields are applied; this is a raw field-level patch with no side effects (no auto-transition, no decision record created).

---

### `POST /cases/{id}/decision` — Committee Review / Final Decision

#### Purpose
Records the committee's (or reviewing officer's) decision on a case: approve, reject, or request more information.

#### Authentication
Employee (JWT Required). **No role check** — any authenticated employee, not just `COMMITTEE_HEAD`, can submit a decision.

#### Request Headers
```
Authorization: Bearer <token>
Content-Type: application/json
```

#### Path Parameters

| Parameter | Type | Required | Description |
|---|---|---|---|
| `id` | `Long` | Yes | Case id. |

#### Query Parameters
None.

#### Request Body

```json
{
  "decisionType": "APPROVED",
  "notes": "Approved based on Scenario 1 — extended term reduces installment to an affordable level.",
  "requestedInstallment": 260.00,
  "selectedScenarioId": 1
}
```

| Field | Type | Required | Validation | Description |
|---|---|---|---|---|
| `decisionType` | `DecisionType` | Yes | `@NotNull` | `APPROVED`, `REJECTED`, or `NEED_MORE_INFORMATION`. |
| `notes` | `String` | No | none | Committee notes; becomes `rejection.reason` on the mobile side if rejected. |
| `requestedInstallment` | `BigDecimal` | Yes | `@NotNull` | The (possibly committee-edited) installment; persisted to the case's `RestructuringOrder`. |
| `selectedScenarioId` | `Long` | No | none | Id of one of this case's 3 `restructuringScenarios`. Must belong to this case. |

`committeeName` is **not** a field on this DTO — it's derived server-side (see Business Rules).

#### Successful Response

**200 OK**
```json
{
  "id": 701,
  "decisionType": "APPROVED",
  "notes": "Approved based on Scenario 1 — extended term reduces installment to an affordable level.",
  "committeeName": "Amman Main Branch Committee",
  "decidedByName": "Dana Hijazi",
  "decidedById": 3,
  "requestedInstallment": 260.00,
  "selectedScenarioId": 1,
  "decidedAt": "2026-07-26T09:40:00"
}
```
See [`DecisionResponse`](common-models.md#case-management-dtos).

#### Error Responses
- **400 Bad Request** — missing `decisionType`/`requestedInstallment`:
  ```json
  {
    "error": "Validation failed",
    "fields": { "requestedInstallment": "must not be null" }
  }
  ```
- **404 Not Found** — case not found, deciding employee not found (should not occur for a valid JWT), or `selectedScenarioId` doesn't exist / doesn't belong to this case (a cross-case scenario id is treated as not-found, not forbidden):
  ```json
  { "error": "Restructuring scenario not found with id: 1" }
  ```
- **401/403** — missing/invalid JWT.

#### Validation Rules
`@NotNull` on `decisionType` and `requestedInstallment`.

#### Business Rules
- **Deciding employee** is identified from the JWT principal's email — not passed in the body.
- **`committeeName` derivation**: populated as `"{officer's branch, or 'Head Office'} Committee"` **only** if the deciding employee's role is `COMMITTEE_HEAD`; `OFFICER`-role deciders get `committeeName: null`. This value can never be supplied by the client.
- **Resubmitting a decision does not error** — there is no "cannot decide twice" rejection. Instead, any prior `Decision` on the case is deleted and replaced by the new one (case status is re-derived from the new `decisionType`). If you need an audit trail of decision history, note that this API keeps only the *current* decision, not a log of prior ones.
- `requestedInstallment` from this call overwrites the case's `RestructuringOrder.requestedInstallment` — i.e. submitting a decision is also how the committee finalizes/edits the installment amount.
- `decisionType` maps directly to the resulting `CaseStatus`: `APPROVED→APPROVED`, `REJECTED→REJECTED`, `NEED_MORE_INFORMATION→NEED_MORE_INFORMATION`.
- Once a case is `APPROVED`/`REJECTED`, it moves out of the active `GET /cases` list and into `GET /history`.

#### Security
JWT Required, any role. No ownership check tying a case to its `assignedOfficer` — any authenticated employee can decide on any active case.

---

### `DELETE /cases/{id}/decision`

#### Purpose
Undoes a committee decision — removes the recorded `Decision` and returns the case to `UNDER_REVIEW`, moving it back out of History and into the active Cases queue.

#### Authentication
Employee (JWT Required).

#### Request Headers
```
Authorization: Bearer <token>
```

#### Path Parameters

| Parameter | Type | Required | Description |
|---|---|---|---|
| `id` | `Long` | Yes | Case id. |

#### Query Parameters
None.

#### Request Body
None.

#### Successful Response

**200 OK** — full `CaseDetailResponse` with `status: "UNDER_REVIEW"` and `decision: null`.

#### Error Responses
- **400 Bad Request** — case has no decision to cancel:
  ```json
  { "error": "Case 42 has no decision to cancel." }
  ```
- **404 Not Found** — case doesn't exist.
- **401/403** — missing/invalid JWT.

#### Business Rules
Regardless of the prior `decisionType` (`APPROVED`, `REJECTED`, or `NEED_MORE_INFORMATION`), the case unconditionally resets to `UNDER_REVIEW` — there's no distinct "un-reject vs un-approve" behavior.

---

## Notes

### `POST /cases/{id}/notes`

#### Purpose
Adds a review note to a case.

#### Authentication
Employee (JWT Required).

#### Request Headers
```
Authorization: Bearer <token>
Content-Type: application/json
```

#### Path Parameters

| Parameter | Type | Required | Description |
|---|---|---|---|
| `id` | `Long` | Yes | Case id. |

#### Request Body

```json
{ "content": "Called the customer to confirm employment status — verified." }
```

| Field | Type | Required | Validation | Description |
|---|---|---|---|---|
| `content` | `String` | Yes | `@NotBlank` | Note text. |

#### Successful Response

**200 OK**
```json
{
  "id": 9002,
  "content": "Called the customer to confirm employment status — verified.",
  "authorName": "Sara Masri",
  "authorId": 1,
  "createdAt": "2026-07-24T10:00:00",
  "updatedAt": null,
  "edited": false
}
```

#### Error Responses
- **400 Bad Request** — blank content.
- **404 Not Found** — case not found; author employee not found (JWT edge case).
- **401/403** — missing/invalid JWT.

#### Business Rules
**Side effect**: if the case's current status is `SUBMITTED` (i.e. it's a fresh mobile self-submission no one has looked at yet), adding the first note automatically transitions it to `UNDER_REVIEW` — this models "an employee has started reviewing it."

---

### `GET /cases/{id}/notes`

#### Purpose
Lists all notes on a case, oldest first.

#### Authentication
Employee (JWT Required).

#### Path Parameters

| Parameter | Type | Required | Description |
|---|---|---|---|
| `id` | `Long` | Yes | Case id. |

#### Successful Response

**200 OK**
```json
[
  { "id": 9001, "content": "Documents received, starting review.", "authorName": "Sara Masri", "authorId": 1, "createdAt": "2026-07-21T08:00:00", "updatedAt": null, "edited": false },
  { "id": 9002, "content": "Called the customer to confirm employment status — verified.", "authorName": "Sara Masri", "authorId": 1, "createdAt": "2026-07-24T10:00:00", "updatedAt": null, "edited": false }
]
```
Plain array — **not** wrapped in `PagedResponse` (no pagination on notes).

#### Error Responses
- **404 Not Found** — case not found.
- **401/403** — missing/invalid JWT.

---

### `PUT /cases/{id}/notes/{noteId}`

#### Purpose
Edits an existing note.

#### Authentication
Employee (JWT Required). No "only the original author can edit" restriction — any authenticated employee can edit any note on that case.

#### Path Parameters

| Parameter | Type | Required | Description |
|---|---|---|---|
| `id` | `Long` | Yes | Case id. |
| `noteId` | `Long` | Yes | Note id. Must belong to `id` — a note id from a different case 404s. |

#### Request Body

```json
{ "content": "Called the customer to confirm employment status — verified via HR portal." }
```
Same shape as `POST /cases/{id}/notes`.

#### Successful Response

**200 OK** — updated note with `updatedAt` now populated and `edited: true`:
```json
{
  "id": 9002,
  "content": "Called the customer to confirm employment status — verified via HR portal.",
  "authorName": "Sara Masri",
  "authorId": 1,
  "createdAt": "2026-07-24T10:00:00",
  "updatedAt": "2026-07-24T10:05:00",
  "edited": true
}
```

#### Error Responses
- **400 Bad Request** — blank content.
- **404 Not Found** — note doesn't exist, or exists but under a different case id.
- **401/403** — missing/invalid JWT.

---

### `DELETE /cases/{id}/notes/{noteId}`

#### Purpose
Deletes a note.

#### Authentication
Employee (JWT Required).

#### Path Parameters

| Parameter | Type | Required | Description |
|---|---|---|---|
| `id` | `Long` | Yes | Case id. |
| `noteId` | `Long` | Yes | Note id. Must belong to `id`. |

#### Successful Response

**204 No Content** — empty body.

#### Error Responses
- **404 Not Found** — note doesn't exist, or belongs to a different case.
- **401/403** — missing/invalid JWT.

---

## History

### `GET /history`

#### Purpose
Paginated, filterable list of **decided** cases (approved or rejected) for the History screen — the audit view of committee outcomes.

#### Authentication
Employee (JWT Required).

#### Request Headers
```
Authorization: Bearer <token>
```

#### Query Parameters

| Parameter | Type | Required | Description |
|---|---|---|---|
| `search` | `String` | No | Case-insensitive substring match against customer full name or application number. |
| `decisionType` | `String` | No | `APPROVED`, `REJECTED`, or `NEED_MORE_INFORMATION`. Invalid value → `400`. |
| `page` | `int` | No | 1-based. Default `1`. |
| `pageSize` | `int` | No | Default `10`. |

Example:
```
GET /history?decisionType=REJECTED&page=1&pageSize=10
```

#### Successful Response

**200 OK**
```json
{
  "items": [
    {
      "id": 40,
      "applicationNumber": "APP-2026-000040",
      "customerName": "Lina Sarayrah",
      "accountNumber": "JO12CITI2000000000998877",
      "loanType": "BUSINESS",
      "remainingBalance": 15200.00,
      "decisionType": "REJECTED",
      "decidedByName": "Dana Hijazi",
      "committeeName": "Amman Main Branch Committee",
      "decisionNotes": "Insufficient net income relative to requested installment reduction.",
      "decidedAt": "2026-07-18T13:20:00",
      "createdAt": "2026-07-10T09:00:00"
    }
  ],
  "total": 29,
  "page": 1,
  "pageSize": 10,
  "totalPages": 3
}
```
See [`PagedResponse`](common-models.md#shared-envelope-models) wrapping [`HistoryItemResponse`](common-models.md#history-dtos).

#### Error Responses
- **400 Bad Request** — invalid `decisionType`.
- **401/403** — missing/invalid JWT.

#### Pagination
Same 1-based `page`/`pageSize` convention as `GET /cases`.

#### Business Rules
- "History" = cases with status **`APPROVED` or `REJECTED`** only. Note: `CANCELLED` and `NEED_MORE_INFORMATION` cases are **not** included here even though they're no longer in the primary active review queue in the same sense — cancelled requests currently have no dedicated list endpoint in this codebase.
- Results are always sorted by `updatedAt DESC` (not client-configurable — there is no `sortBy` param on this endpoint, unlike `GET /cases`).
- This is a decided-case log, not a full audit trail — it does not record login activity, every intermediate status transition, or document uploads; only the current (possibly re-decided) `Decision` per case.

---

## AI Evaluation (Shared / Needs Verification)

### `POST /ai/process`

#### ⚠️ Cross-reference note
This endpoint is **not called by the React web frontend** in this repository — `replan-frontend-web`'s `apiEndpoints.js` and every `*Service.js` file were searched and none reference `/ai/process`. There is also no Flutter codebase to check. Nothing else in the Java backend (`CaseService`, `MobileRestructuringService`, etc.) invokes `AIService`/`AIClient` either — `AIController` is the **only** entry point, and it currently has no confirmed caller anywhere in this codebase.

**Classification: Shared (Needs Verification).** Given its function — generating the `restructuringScenarios` shown in `CaseDetailResponse` and consumed indirectly by both the web case-review screen and the mobile result screen — it conceptually serves both apps' data, but as shipped, no client (web or mobile) triggers it directly over HTTP. It is most plausibly intended to be invoked from a not-yet-implemented "run AI evaluation" button in the web dashboard, or a backend job. Verify with the team before building a client integration against it.

#### Purpose
Forwards a case's customer, loan, restructuring-request, and document data to an external AI microservice, which performs two-stage analysis: (1) extract and validate a salary statement from uploaded documents, and (2) generate restructuring scenarios plus a rule-based priority score. The scenarios in the response are persisted as `RestructuringScenario` rows linked to the case.

#### Authentication
Employee (JWT Required) — falls under `.anyRequest().authenticated()`; no role restriction.

#### Request Headers
```
Authorization: Bearer <token>
Content-Type: application/json
```

#### Path / Query Parameters
None.

#### Request Body

```json
{
  "id": 42,
  "applicationNumber": "APP-2026-000042",
  "status": "UNDER_REVIEW",
  "priority": null,
  "createdAt": "2026-07-20T11:00:00",
  "updatedAt": "2026-07-22T09:30:00",
  "customer": {
    "id": 15,
    "name": "Ahmad Obaidat",
    "nationalId": "9876543210",
    "birthDate": "1988-04-12",
    "employer": "Jordan Ahli Bank",
    "monthlySalary": "1200.50",
    "netSalary": "980.00",
    "email": "ahmad.obaidat@example.com",
    "phone": "+962 79 555 1212"
  },
  "loan": {
    "id": 913,
    "accountNumber": "JO71ARAB1000000000123456789",
    "loanType": "PERSONAL",
    "originalAmount": "12000.00",
    "remainingBalance": "8450.00",
    "currentInstallment": "375.00",
    "interestRate": "6.50",
    "termMonths": 36,
    "loanStartDate": "2024-03-01",
    "loanMaturityDate": "2027-03-01",
    "loanStatus": "ACTIVE"
  },
  "restructuringRequest": {
    "reason": "Reduced income after job change; requesting a lower monthly installment.",
    "type": "DECREASE"
  },
  "documents": [
    { "type": "salary_statement", "file": "cases/APP-2026-000042/salary-statement.pdf" }
  ]
}
```
Every field of [`AIRequest`](common-models.md#ai-evaluation-dtos) is serialized explicitly, including `null`s (`@JsonInclude(ALWAYS)`), because the external AI service's contract expects explicit nulls rather than omitted keys.

There are **no Bean Validation annotations anywhere on `AIRequest` or its nested DTOs** — `@Valid` is present on the controller parameter but currently has no practical effect (nothing to validate against).

#### Successful Response

**200 OK**
```json
{
  "case_id": 42,
  "application_number": "APP-2026-000042",
  "status": "processed",
  "stage1": {
    "statement": {
      "employee_name": "Ahmad Obaidat",
      "net_salary": 980.00,
      "payment_date": "2026-06-28",
      "raw_extraction": { "confidence": 0.94, "source": "ocr" }
    },
    "validation": { "passed": true, "issues": [] }
  },
  "stage2": {
    "scenarios": [
      {
        "name": "Extended Term",
        "monthly_installment": 260.00,
        "loan_duration_months": 48,
        "loan_end_date": "2030-07-01",
        "total_interest": 1580.00,
        "total_payment": 14030.00,
        "feasible": true,
        "notes": "Recommended: lowest payment shock relative to net salary."
      }
    ],
    "priority": {
      "level": "HIGH",
      "votes": [
        { "rule_name": "income_drop_ratio", "level": "HIGH", "matched": ["net_salary_below_installment_threshold"], "detail": "Requested installment exceeds 35% of net salary." }
      ]
    }
  },
  "generated_at": "2026-07-24T10:05:00Z"
}
```
Field reference: [`AIResponse`](common-models.md#ai-evaluation-dtos) and nested DTOs.

#### Error Responses
- **400 Bad Request** — malformed JSON body.
- **401/403** — missing/invalid JWT.
- **404 Not Found** — the AI response's `case_id` doesn't match any `LoanCase` in this database (thrown as `AIException`, but note: this actually maps through the `AIException` handler, not the 404 handler — see below).
- **502 Bad Gateway** — AI microservice unreachable (connection refused, timeout after the configured 120s read timeout):
  ```json
  { "error": "AI service error: Connect timed out calling POST /cases/process (5000ms) — is the AI service reachable at http://127.0.0.1:8000?" }
  ```
- **Upstream status echoed** — if the AI service itself returns a 4xx/5xx (e.g. it rejected the payload), that exact status is returned:
  ```json
  { "error": "AI service error: 422 Unprocessable Entity from AI service" }
  ```
- **500 Internal Server Error** — `AIResponse` had no `stage2.scenarios` link-target (`case_id` missing or unmatched) surfaces as an `AIException` with no status code, defaulting to `502`:
  ```json
  { "error": "AI service error: No LoanCase found for case_id 42" }
  ```

#### Business Rules
- The external AI service is a **separate HTTP microservice** (not OpenAI/Anthropic, no API key — plain REST), reached at a configurable base URL (`ai.base-url`, default `http://127.0.0.1:8000`), with a 5s connect timeout and a **120s read timeout** (implying non-trivial processing time on the AI side).
- Only **Stage 2 scenarios** are persisted (as `RestructuringScenario` rows linked to the `LoanCase` by `case_id`); Stage 1 (salary statement extraction/validation) and the priority/vote rationale are returned in the HTTP response but **not stored** anywhere — a client that needs this data must capture it from the response itself.
- If `case_id` is missing from the AI response, or doesn't match an existing case, the whole call fails loudly (`AIException`) rather than silently skipping persistence.
- No CRIF credit-bureau API integration exists anywhere in this codebase — "CRIF" appears only as a static document-category label (`"CRIF Document"`) in seed data and Swagger descriptions, not as a live external call.

#### Security
JWT Required, any role, no ownership check.