# Flutter Mobile APIs

These endpoints back the customer-facing mobile app. **No Flutter source tree exists in this repository** — classification below is based on direct backend evidence, not observed client calls:
- All 7 endpoints live in the dedicated `com.replan.mobile` package, separate from every web-dashboard package (`cases`, `employee`, `history`, `auth`).
- `SecurityConfig` explicitly labels this route group in a code comment: *"Mobile (Flutter) endpoints: customer auth doesn't exist yet..."*.
- The React web app's `apiEndpoints.js` does not reference any of these paths (confirmed by reading `replan-frontend-web/src/constants/apiEndpoints.js` and every service file under `src/features/*/services`).

**Used By: Flutter** for every endpoint in this file.

Authentication for all endpoints below is the **mobile stub** described in [authentication.md](authentication.md#customer-authentication-mobile-stub) — an `X-Customer-Id` header, not a JWT. There is no file upload (multipart) endpoint anywhere in this module, and no pagination on any list field.

---

## Home Dashboard

### `GET /home/dashboard`

#### Purpose
Returns the data for the mobile app's Home screen: greeting, account balances, and the list of the customer's bank accounts.

#### Authentication
Customer (mobile stub — `X-Customer-Id` header).

#### Request Headers
```
X-Customer-Id: 7
```

#### Path Parameters
None.

#### Query Parameters
None.

#### Request Body
None.

#### Successful Response

**200 OK**
```json
{
  "customerName": "Ahmad",
  "greeting": "Good Morning",
  "dateLabel": "Friday, July 24",
  "totalBalance": 4820.75,
  "availableBalance": 4570.75,
  "monthlySpending": 612.30,
  "currency": "JOD",
  "accounts": [
    {
      "id": "101",
      "name": "Primary Current Account",
      "maskedNumber": "**** 4821",
      "balance": 3200.50,
      "currency": "JOD",
      "type": "current"
    },
    {
      "id": "102",
      "name": "Savings Account",
      "maskedNumber": "**** 9034",
      "balance": 1620.25,
      "currency": "JOD",
      "type": "savings"
    }
  ]
}
```

See [`HomeDashboardResponse`](common-models.md#mobile-dtos) and [`AccountResponse`](common-models.md#mobile-dtos) for the full field reference.

#### Error Responses
- **401 Unauthorized** — missing/invalid/unknown `X-Customer-Id` (see [error-responses.md](error-responses.md#401-unauthorized)).
- **500 Internal Server Error** — unexpected failure.

#### Business Rules
- `totalBalance` = sum of all account balances for the customer.
- `availableBalance` = sum of each account's `availableBalance` if set, else falls back to that account's `balance` (no separate holds concept exists).
- `currency` = first account's currency, or `"JOD"` if the customer has zero accounts.
- `monthlySpending` is a **demo-seeded figure**, not backed by a real transaction ledger (there is no transactions table in this system).
- `customerName` is just the first whitespace-delimited token of the customer's full name.
- `greeting` is computed from server time: before 12:00 → "Good Morning", before 18:00 → "Good Afternoon", else "Good Evening".

#### Security
Customer-scoped by the resolved `X-Customer-Id` — no cross-customer data is possible since accounts are looked up strictly by the resolved customer's id.

---

## Loans

### `GET /loans/details/{id}`

#### Purpose
Returns full detail for a single loan, including its current restructuring eligibility, for the mobile Loan Details screen.

#### Authentication
Customer (mobile stub).

#### Request Headers
```
X-Customer-Id: 7
```

#### Path Parameters

| Parameter | Type | Required | Description |
|---|---|---|---|
| `id` | `Long` | Yes | Loan id. |

#### Query Parameters
None.

#### Request Body
None.

#### Successful Response

**200 OK**
```json
{
  "id": "913",
  "name": "Personal Loan",
  "status": "eligible_for_restructuring",
  "remainingBalance": 8450.00,
  "originalLoanAmount": 12000.00,
  "interestRate": 6.50,
  "monthlyPayment": 375.00,
  "remainingTermMonths": 22,
  "nextPaymentDate": "2026-08-15",
  "loanStartDate": "2024-03-01",
  "currency": "JOD"
}
```

See [`LoanDetailsResponse`](common-models.md#mobile-dtos) for the full field reference.

#### Error Responses
- **401 Unauthorized** — invalid/missing `X-Customer-Id`.
- **403 Forbidden** — the loan exists but does not belong to the authenticated customer:
  ```json
  { "error": "This loan does not belong to the authenticated customer." }
  ```
- **404 Not Found** — no loan with that id:
  ```json
  { "error": "Loan not found with id: 913" }
  ```

#### Business Rules
- `status` is one of `eligible_for_restructuring` / `under_review` / `not_eligible`, derived by `LoanEligibilityService`:
  - `under_review` if the loan already has an open case (`CaseStatus` in `[SUBMITTED, UNDER_REVIEW, NEED_MORE_INFORMATION]`).
  - `eligible_for_restructuring` if the loan's own status is `ACTIVE` and there's no open case.
  - `not_eligible` otherwise (e.g. loan is `CLOSED`/`RESTRUCTURED`).
- `remainingTermMonths` is computed from `maturityDate` if present (months between now and maturity, floored at 0), else falls back to the loan's stored `termMonths`.
- `nextPaymentDate` is **derived, not stored** — anchored to `startDate` and a fixed monthly billing cycle, capped at `maturityDate`.
- `name` is a display label derived purely from `loanType` (`PERSONAL` → "Personal Loan", `BUSINESS` → "Business Loan", `EDUCATION` → "Education Loan", `OTHER` → "Loan") — loans have no product-nickname field.
- `currency` is always `"JOD"` (hardcoded constant, no per-loan currency column).

---

## Restructuring Requests

> Architectural note: a mobile "restructuring request" **is** a `LoanCase` — the exact same entity and workflow the internal committee side uses (`CaseService`, `Decision`, `RestructuringOrder`). A request submitted through the mobile app shows up in the web dashboard's Cases queue indistinguishably from one an officer opened manually.

### `POST /requestRestructure`

#### Purpose
Customer-initiated submission of a new loan-restructuring request.

#### Authentication
Customer (mobile stub).

#### Request Headers
```
X-Customer-Id: 7
Content-Type: application/json
```

#### Path Parameters
None.

#### Query Parameters
None.

#### Request Body

```json
{
  "loanId": 913,
  "restructuringType": "Easy Pay",
  "reasonOfRestructure": "Reduced income after job change; requesting a lower monthly installment."
}
```

| Field | Type | Required | Validation | Description |
|---|---|---|---|---|
| `loanId` | `Long` | Yes | `@NotNull(message = "loanId is required")` | Must belong to the authenticated customer. |
| `restructuringType` | `String` | Yes | `@NotBlank(message = "restructuringType is required")` | `"Easy Pay"` or `"Fast Pay"` (case/space-insensitive; parsed into `RestructuringType.EASY_PAY`/`FAST_PAY`). |
| `reasonOfRestructure` | `String` | Yes | `@NotBlank(message = "reasonOfRestructure is required")` | Free-text hardship/reason statement. |

#### Successful Response

**200 OK**
```json
{
  "requestId": "LR-2026-000031",
  "status": "submitted",
  "submittedAt": "2026-07-24T10:15:32Z",
  "estimatedReviewTime": "3-5 Business Days",
  "nextStepMessage": "We'll review your request and get back to you shortly."
}
```

See [`RequestRestructureResponse`](common-models.md#mobile-dtos).

#### Error Responses
- **400 Bad Request** — missing required field(s), or unrecognized `restructuringType`:
  ```json
  { "error": "Unsupported restructuringType: Balloon Payment" }
  ```
- **401 Unauthorized** — invalid `X-Customer-Id`.
- **403 Forbidden** — `loanId` doesn't belong to the authenticated customer.
- **404 Not Found** — no loan with that id.
- **409 Conflict** — loan is not eligible (already has an open case, or its own status isn't `ACTIVE`):
  ```json
  { "error": "This loan is not currently eligible for restructuring (already under review or inactive)." }
  ```

#### Validation Rules
`@NotNull` on `loanId`; `@NotBlank` on `restructuringType` and `reasonOfRestructure`. Bean Validation failures return the standard `400` shape (see [error-responses.md](error-responses.md#400-bad-request)); an *unparseable* (but non-blank) `restructuringType` is instead caught later in the service and thrown as `MobileValidationException` → `400` with a specific message.

#### Business Rules
- **Ownership check**: the loan must belong to the authenticated customer, or `403`.
- **Eligibility check (the "no duplicate open request" rule)**: a loan with any existing case in `CaseStatus.ACTIVE` (`SUBMITTED`/`UNDER_REVIEW`/`NEED_MORE_INFORMATION`), or whose own `LoanStatus` isn't `ACTIVE`, cannot be restructured again — `409`.
- On success, a new `LoanCase` is created with `status = SUBMITTED`, `priority = MEDIUM`, and application number format `LR-{year}-{6-digit id}` (e.g. `LR-2026-000031`) — distinct prefix from officer-opened cases (`APP-...`).
- A `RestructuringOrder` is auto-seeded from the loan's *current* values (since the mobile form only collects type + reason, not target term/installment): `requestedInstallment = loan.currentInstallment`, `currentTermMonths = requestedTermMonths = loan.termMonths`, `hardshipType = OTHER`, `reasonText = reasonOfRestructure`. A committee member can edit these later when deciding (`POST /cases/{id}/decision`).
- `estimatedReviewTime` is a fixed constant string, not calculated from any SLA data.

---

### `GET /trackRestructureRequest`

#### Purpose
Returns the current status and a timeline for a previously submitted restructuring request.

#### Authentication
Customer (mobile stub).

#### Request Headers
```
X-Customer-Id: 7
```

#### Path Parameters
None.

#### Query Parameters

| Parameter | Type | Required | Description |
|---|---|---|---|
| `requestId` | `String` | Yes | Application number, e.g. `LR-2026-000031`. |

#### Request Body
None.

#### Successful Response

**200 OK**
```json
{
  "loanName": "Personal Loan",
  "applicationStatus": "under_review",
  "applicationReference": "LR-2026-000031",
  "submittedDate": "2026-07-24",
  "estimatedCompletion": "3-5 Business Days",
  "timeline": [
    { "title": "Request Submitted", "status": "completed", "date": "2026-07-24", "description": null },
    { "title": "Under Review", "status": "current", "date": null, "description": null },
    { "title": "Decision Pending", "status": "upcoming", "date": null, "description": null }
  ],
  "latestUpdate": {
    "message": "Your application is currently under review. No action is required from you at this time.",
    "lastUpdatedAt": "2026-07-24T14:02:11Z"
  },
  "whatsNext": [
    "Our team will review your submitted documents.",
    "You may be asked for additional information.",
    "You'll be notified once a decision is made."
  ]
}
```

Note: fields with `@JsonInclude(NON_NULL)` on `TimelineStepResponse` (`date`, `description`) are actually **omitted** from the real JSON when `null`, not sent as literal `null` — shown above for clarity only.

See [`TrackRequestResponse`](common-models.md#mobile-dtos) for the full field reference.

#### Error Responses
- **401 Unauthorized** — invalid `X-Customer-Id`.
- **403 Forbidden** — request exists but belongs to a different customer.
- **404 Not Found** — no request with that `requestId`.

#### Business Rules
- `applicationStatus` uses the mobile status vocabulary, not the raw `CaseStatus` name — see the [mapping table](common-models.md#mobile-facing-status-vocabulary-mobilestatusmapperapplicationstatus).
- `timeline` is always exactly 3 steps: "Request Submitted" (always `completed`), "Under Review" (`current` if not yet decided and status isn't `SUBMITTED`; `completed` if decided; else `upcoming`), "Decision Pending" (`completed` if decided else `upcoming`).
- `latestUpdate.message` is chosen per current `CaseStatus` from a fixed lookup table (see [common-models.md](common-models.md)).
- `whatsNext` is a fixed 3-item static list, not dynamically generated.

---

### `POST /cancelRestructure`

#### Purpose
Cancels a customer's own in-flight restructuring request.

#### Authentication
Customer (mobile stub).

#### Request Headers
```
X-Customer-Id: 7
Content-Type: application/json
```

#### Path / Query Parameters
None.

#### Request Body

```json
{ "requestId": "LR-2026-000031" }
```

| Field | Type | Required | Validation | Description |
|---|---|---|---|---|
| `requestId` | `String` | Yes | `@NotBlank(message = "requestId is required")` | Application number to cancel. |

#### Successful Response

**200 OK**
```json
{
  "applicationReference": "LR-2026-000031",
  "status": "cancelled",
  "cancellationDate": "2026-07-24"
}
```

#### Error Responses
- **400 Bad Request** — missing `requestId`.
- **401 Unauthorized** — invalid `X-Customer-Id`.
- **403 Forbidden** — request belongs to a different customer.
- **404 Not Found** — no request with that id.
- **409 Conflict** — request isn't in a cancellable state:
  ```json
  { "error": "This request is not in a cancellable state (NEED_MORE_INFORMATION)." }
  ```

#### Business Rules
- **Cancellable states are `SUBMITTED` and `UNDER_REVIEW` only.** `NEED_MORE_INFORMATION` is deliberately excluded (per the product spec referenced in code comments) — a customer who's been asked for more information cannot cancel from this endpoint, they must respond via `POST /additionalInformation` first (or the case must otherwise move states).
- Cancelling sets the case's `status` to `CANCELLED`. The underlying loan itself is left untouched.
- There is no "undo cancel" endpoint for customers.

---

### `POST /additionalInformation`

#### Purpose
Signals that the customer has provided the additional information the committee requested, moving the request back into active review.

#### Authentication
Customer (mobile stub).

#### Request Headers
```
X-Customer-Id: 7
Content-Type: application/json
```

#### Path / Query Parameters
None.

#### Request Body

```json
{ "requestId": "LR-2026-000031" }
```

| Field | Type | Required | Validation | Description |
|---|---|---|---|---|
| `requestId` | `String` | Yes | `@NotBlank(message = "requestId is required")` | Application number the customer is responding to. |

#### Successful Response

**200 OK**
```json
{
  "requestId": "LR-2026-000031",
  "status": "under_review"
}
```

#### Error Responses
- **400 Bad Request** — missing `requestId`.
- **401 Unauthorized** — invalid `X-Customer-Id`.
- **403 Forbidden** — request belongs to a different customer.
- **404 Not Found** — no request with that id.
- **409 Conflict** — the case is not currently awaiting additional information:
  ```json
  { "error": "This request is not currently awaiting additional information." }
  ```

#### Business Rules
- Only legal when the case's current status is exactly `NEED_MORE_INFORMATION` — this is the "cannot respond twice / out of order" guard.
- On success, transitions the case to `UNDER_REVIEW`.
- Note: this endpoint does not actually accept or persist *what* additional information was provided (no file/text field in the request body) — it only flips the status. Any actual document/data submission would need to happen through another channel not present in this codebase.

---

### `GET /restructureRequests/{requestId}/result`

#### Purpose
Returns the final decision (approved terms or rejection reason) once a committee has decided on the request.

#### Authentication
Customer (mobile stub).

#### Request Headers
```
X-Customer-Id: 7
```

#### Path Parameters

| Parameter | Type | Required | Description |
|---|---|---|---|
| `requestId` | `String` | Yes | Application number, e.g. `LR-2026-000031`. |

#### Query Parameters
None.

#### Request Body
None.

#### Successful Response — Approved

**200 OK**
```json
{
  "requestId": "LR-2026-000031",
  "status": "approved",
  "decidedAt": "2026-07-26T09:40:00Z",
  "approvedTerms": {
    "monthlyPayment": 260.00,
    "interestRate": 6.50,
    "remainingTermMonths": 30,
    "effectiveDate": "2026-07-26",
    "currency": "JOD"
  }
}
```

#### Successful Response — Rejected

**200 OK**
```json
{
  "requestId": "LR-2026-000031",
  "status": "rejected",
  "decidedAt": "2026-07-26T09:40:00Z",
  "rejection": {
    "reason": "Your current financial information does not meet the eligibility requirements for loan restructuring at this time."
  }
}
```
`approvedTerms` and `rejection` are mutually exclusive and the unused one is **omitted from the JSON entirely** (`@JsonInclude(NON_NULL)`), not sent as `null`.

#### Error Responses
- **401 Unauthorized** — invalid `X-Customer-Id`.
- **403 Forbidden** — request belongs to a different customer.
- **404 Not Found** — no request with that id.
- **409 Conflict** — not yet decided:
  ```json
  { "error": "This application has not been decided yet (UNDER_REVIEW)." }
  ```

#### Business Rules
- Only callable once the case's status is `APPROVED` or `REJECTED`.
- `approvedTerms.monthlyPayment` prefers the committee's `selectedScenario.monthlyInstallment` (an AI-generated scenario), falling back to the case's `RestructuringOrder.requestedInstallment`, and ultimately to the loan's own `currentInstallment` if neither exists.
- `approvedTerms.interestRate` always comes from the loan itself (restructuring doesn't change interest rate in this model).
- `rejection.reason` comes from the committee's decision notes if provided, else a fixed generic message.

---

## Cross-Reference Summary

| Endpoint | Used By |
|---|---|
| `GET /home/dashboard` | Flutter |
| `GET /loans/details/{id}` | Flutter |
| `POST /requestRestructure` | Flutter |
| `GET /trackRestructureRequest` | Flutter |
| `POST /cancelRestructure` | Flutter |
| `POST /additionalInformation` | Flutter |
| `GET /restructureRequests/{requestId}/result` | Flutter |