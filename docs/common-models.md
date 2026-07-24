# Common Models

Reference for every DTO, entity-backed field set, and enumeration used across the RePlan API. Field tables list the exact Java type, nullability, validation, and description. Where a DTO is a Lombok class the getter/setter/builder style is noted; where it's a Java `record`, fields are immutable and accessed via `fieldName()` (relevant only to the internal AI request/response contract — every HTTP-facing DTO in this API uses Lombok classes).

> Base URL: `http://localhost:8081` (docker-compose `api` service). No global context path — all paths below are relative to the host root.

---

## Table of contents

- [Authentication DTOs](#authentication-dtos)
- [Employee / Users DTOs](#employee--users-dtos)
- [Case Management DTOs](#case-management-dtos)
- [History DTOs](#history-dtos)
- [Mobile DTOs](#mobile-dtos)
- [AI Evaluation DTOs](#ai-evaluation-dtos)
- [Shared Envelope Models](#shared-envelope-models)
- [Enumerations](#enumerations)
- [Entities (for context)](#entities-for-context)

---

## Authentication DTOs

### `LoginRequest`
Lombok `@Getter @Setter` class. Body of `POST /auth/login`.

| Field | Type | Required | Validation | Description |
|---|---|---|---|---|
| `email` | `String` | Yes | `@Email`, `@NotBlank` | Employee's login email. |
| `password` | `String` | Yes | `@NotBlank` | Plaintext password (verified against BCrypt hash). |

### `AuthLoginResponse`
Lombok `@Getter @Builder` class. Response of `POST /auth/login`.

| Field | Type | Nullable | Description |
|---|---|---|---|
| `token` | `String` | No | Signed JWT (HS256). Send as `Authorization: Bearer <token>` on subsequent requests. |
| `employee` | `EmployeeResponse` | No | The authenticated employee's profile (see below). |

### `AuthLogoutResponse`
Lombok `@Getter @Builder` class. Response of `POST /auth/logout`.

| Field | Type | Nullable | Description |
|---|---|---|---|
| `message` | `String` | No | Always the literal string `"Logged out successfully"`. Logout is stateless — no token is invalidated server-side. |

---

## Employee / Users DTOs

### `EmployeeResponse`
Lombok `@Getter @Builder` class. Returned by `POST /auth/login` (nested), `GET /users/me`, `PATCH /users/me`.

| Field | Type | Nullable | Description |
|---|---|---|---|
| `id` | `Long` | No | Employee's database id. |
| `fullName` | `String` | No | Full display name. |
| `email` | `String` | No | Unique login email. |
| `phone` | `String` | Yes | Phone number, free text. |
| `branch` | `String` | Yes | Branch name, e.g. `"Amman Main Branch"`. |
| `jobTitle` | `String` | Yes | e.g. `"Senior Credit Officer"`. |
| `profilePhoto` | `String` | Yes | URL/path to profile photo. |
| `role` | `String` | No | One of `Role` enum values: `OFFICER`, `COMMITTEE_HEAD`. |
| `createdAt` | `LocalDateTime` (ISO 8601) | No | Account creation timestamp. |

### `UpdateProfileRequest`
Lombok `@Getter @Setter` class. Body of `PATCH /users/me`. **No Bean Validation annotations exist on this DTO** — every field is optional, and any field left `null`/omitted is left unchanged (partial-update semantics enforced manually in `EmployeeService`, not by `@Valid`).

| Field | Type | Required | Validation | Description |
|---|---|---|---|---|
| `fullName` | `String` | No | none | If present (non-null), replaces the employee's full name. |
| `phone` | `String` | No | none | If present, replaces phone. |
| `branch` | `String` | No | none | If present, replaces branch. |
| `jobTitle` | `String` | No | none | If present, replaces job title. |
| `profilePhoto` | `String` | No | none | If present, replaces profile photo URL/path. |

Note: `email`, `password`, and `role` cannot be changed through this endpoint — there is no field for them and no other endpoint to change them.

---

## Case Management DTOs

### `CaseRequest`
Lombok `@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder` class. Body of `POST /cases`.

| Field | Type | Required | Validation | Description |
|---|---|---|---|---|
| `customerId` | `Long` | Yes | `@NotNull` | Existing customer id. 404 if not found. |
| `loanId` | `Long` | Yes | `@NotNull` | Existing loan id. 404 if not found. |
| `assignedOfficerId` | `Long` | No | none | Existing employee id to assign as officer. 404 if given but not found. |
| `status` | `CaseStatus` | Yes | `@NotNull` | Initial case status. |
| `priority` | `CasePriority` | Yes | `@NotNull` | Initial case priority. |
| `restructuringType` | `RestructuringType` | No | none | `FAST_PAY` or `EASY_PAY`. |

### `UpdateCaseRequest`
Lombok `@Getter @Setter` class. Body of `PATCH /cases/{id}`. **No validation annotations; no `@Valid` on the controller parameter.** Both fields are optional — `null` means "don't change".

| Field | Type | Required | Validation | Description |
|---|---|---|---|---|
| `status` | `CaseStatus` | No | none | New status, or omit/`null` to leave unchanged. |
| `priority` | `CasePriority` | No | none | New priority, or omit/`null` to leave unchanged. |

### `DecisionRequest`
Lombok `@Getter @Setter` class. Body of `POST /cases/{id}/decision`.

| Field | Type | Required | Validation | Description |
|---|---|---|---|---|
| `decisionType` | `DecisionType` | Yes | `@NotNull` | `APPROVED`, `REJECTED`, or `NEED_MORE_INFORMATION`. |
| `notes` | `String` | No | none | Free-text committee notes. |
| `requestedInstallment` | `BigDecimal` | Yes | `@NotNull` | The (possibly committee-edited) monthly installment; persisted to the case's `RestructuringOrder`. |
| `selectedScenarioId` | `Long` | No | none | Id of one of the case's `RestructuringScenario` rows. Must belong to this case or 404. Echoed back in the response. |

`committeeName` is **not** an input field — it is derived server-side from the deciding employee's role/branch.

### `NoteRequest`
Lombok `@Getter @Setter` class. Body of `POST /cases/{id}/notes` and `PUT /cases/{id}/notes/{noteId}`.

| Field | Type | Required | Validation | Description |
|---|---|---|---|---|
| `content` | `String` | Yes | `@NotBlank` | Note text. |

### `CaseDetailResponse`
Lombok `@Getter @Builder` class. Returned by `GET /cases/{id}`, `POST /cases`, `PATCH /cases/{id}`, `DELETE /cases/{id}/decision`.

| Field | Type | Nullable | Description |
|---|---|---|---|
| `id` | `Long` | No | Case id. |
| `applicationNumber` | `String` | No | Format `APP-{year}-{6-digit id}`, e.g. `APP-2026-000042`. |
| `status` | `String` | No | `CaseStatus` name. |
| `priority` | `String` | No | `CasePriority` name. |
| `createdAt` / `updatedAt` | `LocalDateTime` | No | Timestamps. |
| `customerId` | `Long` | No | |
| `customerName` | `String` | No | |
| `customerNationalId` | `String` | No | |
| `customerBirthDate` | `LocalDate` | Yes | |
| `customerEmployer` | `String` | Yes | |
| `customerMonthlySalary` | `BigDecimal` | Yes | Gross monthly salary. |
| `customerNetSalary` | `BigDecimal` | Yes | Take-home salary. |
| `customerEmail` | `String` | Yes | |
| `customerPhone` | `String` | Yes | |
| `loanId` | `Long` | No | |
| `accountNumber` | `String` | No | Loan account number. |
| `loanType` | `String` | No | `LoanType` name. |
| `originalAmount` | `BigDecimal` | No | |
| `remainingBalance` | `BigDecimal` | No | |
| `currentInstallment` | `BigDecimal` | No | |
| `interestRate` | `BigDecimal` | No | |
| `termMonths` | `Integer` | No | |
| `loanStartDate` / `loanMaturityDate` | `LocalDate` | Yes | |
| `loanStatus` | `String` | No | `LoanStatus` name. |
| `assignedOfficerId` | `Long` | Yes | |
| `assignedOfficerName` | `String` | Yes | |
| `restructuringOrder` | `RestructuringOrderResponse` | Yes | |
| `documents` | `List<DocumentResponse>` | No | Always exactly 3 (Salary Statement, Supporting Document, CRIF Document). |
| `restructuringScenarios` | `List<RestructuringScenarioResponse>` | No | Always exactly 3 (one recommended), AI-generated. |
| `notes` | `List<NoteResponse>` | No | |
| `decision` | `DecisionResponse` | Yes | `null` until a committee decision is submitted. |

Note: `aiAssessment` and `creditReport` fields do **not** exist on this response (removed from an earlier design).

### `CaseListItemResponse`
Lombok `@Getter @Builder` class. Items inside `PagedResponse` for `GET /cases`.

| Field | Type | Nullable | Description |
|---|---|---|---|
| `id` | `Long` | No | |
| `applicationNumber` | `String` | No | |
| `customerName` | `String` | No | |
| `accountNumber` | `String` | No | |
| `status` | `String` | No | |
| `priority` | `String` | No | |
| `loanType` | `String` | No | |
| `restructuringType` | `String` | Yes | |
| `remainingBalance` | `BigDecimal` | No | |
| `requestedInstallment` | `BigDecimal` | Yes | `null` if the case has no `RestructuringOrder`. |
| `createdAt` / `updatedAt` | `LocalDateTime` | No | |

### `CaseStatsResponse`
Lombok `@Getter @Builder` class. Returned by `GET /cases/stats`.

| Field | Type | Nullable | Description |
|---|---|---|---|
| `totalOpen` | `long` | No | Count of cases with status in `SUBMITTED`, `UNDER_REVIEW`, `NEED_MORE_INFORMATION`. |
| `awaitingDecision` | `long` | No | Count of active cases that have no `Decision` row yet. |

### `DecisionResponse`
Lombok `@Getter @Builder` class. Returned by `POST /cases/{id}/decision`.

| Field | Type | Nullable | Description |
|---|---|---|---|
| `id` | `Long` | No | Decision id. |
| `decisionType` | `String` | No | `DecisionType` name. |
| `notes` | `String` | Yes | |
| `committeeName` | `String` | Yes | `null` unless deciding officer's role is `COMMITTEE_HEAD`. |
| `decidedByName` | `String` | No | Deciding employee's full name. |
| `decidedById` | `Long` | No | Deciding employee's id. |
| `requestedInstallment` | `BigDecimal` | No | Echoed from the case's `RestructuringOrder`. |
| `selectedScenarioId` | `Long` | Yes | |
| `decidedAt` | `LocalDateTime` | No | |

### `DocumentResponse`
Lombok `@Getter @Builder` class. Nested in `CaseDetailResponse.documents`.

| Field | Type | Nullable | Description |
|---|---|---|---|
| `id` | `Long` | No | |
| `name` | `String` | No | One of `"Salary Statement"`, `"Supporting Document"`, `"CRIF Document"`. |
| `status` | `String` | No | `DocumentStatus` name: `PENDING`, `VERIFIED`, `REJECTED`. |
| `fileUrl` | `String` | Yes | Presigned S3 URL (15-min expiry) if AWS is configured, otherwise a mock storage path. `null` if the document has no `storageKey`. |

### `NoteResponse`
Lombok `@Getter @Builder` class.

| Field | Type | Nullable | Description |
|---|---|---|---|
| `id` | `Long` | No | |
| `content` | `String` | No | |
| `authorName` | `String` | No | |
| `authorId` | `Long` | No | |
| `createdAt` | `LocalDateTime` | No | |
| `updatedAt` | `LocalDateTime` | Yes | `null` until the note is edited. |
| `edited` | `boolean` | No | `true` iff `updatedAt != null`. |

### `RestructuringOrderResponse`
Lombok `@Getter @Builder` class. Nested in `CaseDetailResponse.restructuringOrder`.

| Field | Type | Nullable | Description |
|---|---|---|---|
| `requestedInstallment` | `BigDecimal` | No | |
| `currentTermMonths` | `Integer` | No | |
| `requestedTermMonths` | `Integer` | No | |
| `restructureType` | `String` | No | Free text (not a strict enum at the persistence layer). |
| `hardshipType` | `String` | Yes | `HardshipType` name. |
| `reasonText` | `String` | No | |

### `RestructuringScenarioResponse`
Lombok `@Getter @Builder` class. Nested in `CaseDetailResponse.restructuringScenarios`. AI-generated candidate repayment plan.

| Field | Type | Nullable | Description |
|---|---|---|---|
| `id` | `Long` | No | |
| `name` | `String` | No | Scenario label, e.g. `"Extended Term"`. |
| `monthlyInstallment` | `BigDecimal` | No | |
| `loanDurationMonths` | `Integer` | No | |
| `loanEndDate` | `LocalDate` | No | |
| `totalInterest` | `BigDecimal` | No | |
| `totalPayment` | `BigDecimal` | No | |
| `feasible` | `Boolean` | No | Whether the AI engine judged this scenario financially feasible for the customer. |
| `notes` | `String` | Yes | |

---

## History DTOs

### `HistoryItemResponse`
Lombok `@Getter @Builder` class. Items inside `PagedResponse` for `GET /history`.

| Field | Type | Nullable | Description |
|---|---|---|---|
| `id` | `Long` | No | |
| `applicationNumber` | `String` | No | |
| `customerName` | `String` | No | |
| `accountNumber` | `String` | No | |
| `loanType` | `String` | No | |
| `remainingBalance` | `BigDecimal` | No | |
| `decisionType` | `String` | Yes | `null` if somehow no decision exists. |
| `decidedByName` | `String` | Yes | |
| `committeeName` | `String` | Yes | |
| `decisionNotes` | `String` | Yes | |
| `decidedAt` | `LocalDateTime` | Yes | |
| `createdAt` | `LocalDateTime` | No | |

---

## Mobile DTOs

### `RequestRestructureRequest`
Lombok `@Getter @Setter` class. Body of `POST /requestRestructure`.

| Field | Type | Required | Validation | Description |
|---|---|---|---|---|
| `loanId` | `Long` | Yes | `@NotNull(message = "loanId is required")` | Loan to restructure. Must belong to the authenticated customer. |
| `restructuringType` | `String` | Yes | `@NotBlank(message = "restructuringType is required")` | `"Easy Pay"` or `"Fast Pay"` (case/space-insensitive). Unrecognized value → 400. |
| `reasonOfRestructure` | `String` | Yes | `@NotBlank(message = "reasonOfRestructure is required")` | Customer's stated reason. |

### `CancelRestructureRequest`
| Field | Type | Required | Validation | Description |
|---|---|---|---|---|
| `requestId` | `String` | Yes | `@NotBlank(message = "requestId is required")` | Application number of the request to cancel. |

### `AdditionalInformationRequest`
| Field | Type | Required | Validation | Description |
|---|---|---|---|---|
| `requestId` | `String` | Yes | `@NotBlank(message = "requestId is required")` | Application number of the request being responded to. |

### `HomeDashboardResponse`
| Field | Type | Nullable | Description |
|---|---|---|---|
| `customerName` | `String` | No | First token of the customer's full name. |
| `greeting` | `String` | No | `"Good Morning"` / `"Good Afternoon"` / `"Good Evening"` based on server time. |
| `dateLabel` | `String` | No | e.g. `"Friday, July 24"`. |
| `totalBalance` | `BigDecimal` | No | Sum of all account balances. |
| `availableBalance` | `BigDecimal` | No | Sum of available balances (falls back to `balance` per account if unset). |
| `monthlySpending` | `BigDecimal` | No | Demo/seeded figure — not backed by a transaction ledger. |
| `currency` | `String` | No | `"JOD"` (or first account's currency; defaults to `"JOD"` with no accounts). |
| `accounts` | `List<AccountResponse>` | No | |

### `AccountResponse`
| Field | Type | Nullable | Description |
|---|---|---|---|
| `id` | `String` | No | |
| `name` | `String` | No | |
| `maskedNumber` | `String` | No | |
| `balance` | `BigDecimal` | No | |
| `currency` | `String` | No | |
| `type` | `String` | No | Lowercase: `"current"` or `"savings"`. |

### `LoanDetailsResponse`
| Field | Type | Nullable | Description |
|---|---|---|---|
| `id` | `String` | No | |
| `name` | `String` | No | Display name derived from loan type (e.g. `"Personal Loan"`). |
| `status` | `String` | No | `"eligible_for_restructuring"` \| `"under_review"` \| `"not_eligible"`. |
| `remainingBalance` | `BigDecimal` | No | |
| `originalLoanAmount` | `BigDecimal` | No | |
| `interestRate` | `BigDecimal` | No | |
| `monthlyPayment` | `BigDecimal` | No | |
| `remainingTermMonths` | `Integer` | No | Computed from `maturityDate` if present, else `termMonths`. |
| `nextPaymentDate` | `LocalDate` | No | Derived, not stored. |
| `loanStartDate` | `LocalDate` | Yes | |
| `currency` | `String` | No | Always `"JOD"`. |

### `RequestRestructureResponse`
| Field | Type | Nullable | Description |
|---|---|---|---|
| `requestId` | `String` | No | New application number, format `LR-{year}-{6-digit id}`. |
| `status` | `String` | No | Initial mobile-facing status string, e.g. `"submitted"`. |
| `submittedAt` | `OffsetDateTime` | No | UTC. |
| `estimatedReviewTime` | `String` | No | Always `"3-5 Business Days"`. |
| `nextStepMessage` | `String` | No | Fixed guidance text. |

### `TrackRequestResponse`
| Field | Type | Nullable | Description |
|---|---|---|---|
| `loanName` | `String` | No | |
| `applicationStatus` | `String` | No | Mobile status vocabulary (see [Enumerations](#enumerations)). |
| `applicationReference` | `String` | No | |
| `submittedDate` | `LocalDate` | No | |
| `estimatedCompletion` | `String` | Yes | |
| `timeline` | `List<TimelineStepResponse>` | No | 3-step timeline. |
| `latestUpdate` | `LatestUpdateResponse` | No | |
| `whatsNext` | `List<String>` | No | Fixed 3-item guidance list. |

### `TimelineStepResponse`
| Field | Type | Nullable | Description |
|---|---|---|---|
| `title` | `String` | No | e.g. `"Request Submitted"`. |
| `status` | `String` | No | `"completed"` \| `"current"` \| `"upcoming"`. |
| `date` | `LocalDate` | Yes | Omitted from JSON when `null` (`@JsonInclude(NON_NULL)`). |
| `description` | `String` | Yes | Omitted from JSON when `null`. |

### `LatestUpdateResponse`
| Field | Type | Nullable | Description |
|---|---|---|---|
| `message` | `String` | No | Status-specific message. |
| `lastUpdatedAt` | `OffsetDateTime` | Yes | |

### `CancelRestructureResponse`
| Field | Type | Nullable | Description |
|---|---|---|---|
| `applicationReference` | `String` | No | |
| `status` | `String` | No | `"cancelled"`. |
| `cancellationDate` | `LocalDate` | No | |

### `AdditionalInformationResponse`
| Field | Type | Nullable | Description |
|---|---|---|---|
| `requestId` | `String` | No | |
| `status` | `String` | No | New mobile status after transition (`"under_review"`). |

### `RestructureResultResponse`
`@JsonInclude(NON_NULL)` — only one of `approvedTerms`/`rejection` is ever present.

| Field | Type | Nullable | Description |
|---|---|---|---|
| `requestId` | `String` | No | |
| `status` | `String` | No | `"approved"` \| `"rejected"`. |
| `decidedAt` | `OffsetDateTime` | No | |
| `approvedTerms` | `ApprovedTermsResponse` | Yes | Present only when `status = "approved"`. |
| `rejection` | `RejectionResponse` | Yes | Present only when `status = "rejected"`. |

### `ApprovedTermsResponse`
| Field | Type | Nullable | Description |
|---|---|---|---|
| `monthlyPayment` | `BigDecimal` | No | From selected AI scenario, else the case's `RestructuringOrder`, else the loan's current installment. |
| `interestRate` | `BigDecimal` | No | From the loan. |
| `remainingTermMonths` | `Integer` | No | |
| `effectiveDate` | `LocalDate` | No | Date of decision. |
| `currency` | `String` | No | `"JOD"`. |

### `RejectionResponse`
| Field | Type | Nullable | Description |
|---|---|---|---|
| `reason` | `String` | No | From `decision.notes` if present, else a fixed generic message. |

---

## AI Evaluation DTOs

These are used only by the internal `AIClient` ↔ external AI microservice contract and the `POST /ai/process` endpoint (see [web-api.md](web-api.md#ai-evaluation-shared--needs-verification)). All are Java `record`s with no Bean Validation annotations.

### `AIRequest` (outbound to AI service)
| Field | Type | Description |
|---|---|---|
| `id` | `Long` | Case id. |
| `applicationNumber` | `String` | |
| `status` | `String` | Free text, e.g. `"UNDER_REVIEW"`. |
| `priority` | `String` | Free text. |
| `createdAt` / `updatedAt` | `LocalDateTime` | Serialized `yyyy-MM-dd'T'HH:mm:ss`. |
| `customer` | `CustomerDto` | |
| `loan` | `LoanDto` | |
| `restructuringRequest` | `RestructuringRequestDto` | |
| `documents` | `List<DocumentDto>` | Normalized to `[]` if `null`. |

### `CustomerDto`
`id`, `name`, `nationalId`, `birthDate` (`yyyy-MM-dd`), `employer`, `monthlySalary`, `netSalary`, `email`, `phone` — all nullable.

### `LoanDto`
`id`, `accountNumber`, `loanType` (`LoanType`), `originalAmount`, `remainingBalance`, `currentInstallment`, `interestRate`, `termMonths`, `loanStartDate`, `loanMaturityDate`, `loanStatus` (`LoanStatus`) — all nullable.

### `DocumentDto`
`type`, `file` — both nullable strings (file path).

### `RestructuringRequestDto`
`reason`, `type` — both nullable strings (e.g. `type = "DECREASE"`).

### `AIResponse` (inbound from AI service; snake_case JSON via `@JsonProperty`)
| Field | JSON key | Type | Description |
|---|---|---|---|
| `caseId` | `case_id` | `Long` | Must match an existing `LoanCase.id` or the whole request fails. |
| `applicationNumber` | `application_number` | `String` | |
| `status` | `status` | `String` | |
| `stage1` | `stage1` | `Stage1Dto` | Document extraction/validation stage. |
| `stage2` | `stage2` | `Stage2Dto` | Scenario-generation + priority stage. |
| `generatedAt` | `generated_at` | `Instant` | |

### `Stage1Dto` / `StatementDto` / `ValidationDto`
`Stage1Dto`: `statement` (`StatementDto`), `validation` (`ValidationDto`).
`StatementDto`: `employeeName`, `netSalary`, `paymentDate`, `rawExtraction` (free-form `Map<String,Object>`, OCR output).
`ValidationDto`: `passed` (`Boolean`), `issues` (`List<String>`).

### `Stage2Dto` / `ScenarioDto` / `PriorityDto` / `VoteDto`
`Stage2Dto`: `scenarios` (`List<ScenarioDto>`), `priority` (`PriorityDto`).
`ScenarioDto`: `name`, `monthlyInstallment`, `loanDurationMonths`, `loanEndDate`, `totalInterest`, `totalPayment`, `feasible`, `notes`.
`PriorityDto`: `level` (free text, not enum-enforced), `votes` (`List<VoteDto>`).
`VoteDto`: `ruleName`, `level`, `matched` (`List<String>`), `detail` — a single rule-engine explanation for the priority score.

---

## Shared Envelope Models

### `PagedResponse<T>`
Generic pagination envelope used by `GET /cases` and `GET /history`.

| Field | Type | Description |
|---|---|---|
| `items` | `List<T>` | Page content. |
| `total` | `long` | Total element count across all pages. |
| `page` | `int` | **1-indexed** current page number (converted from Spring Data's 0-indexed `Page`). |
| `pageSize` | `int` | Page size used. |
| `totalPages` | `int` | Total number of pages. |

```json
{
  "items": [ { "...": "..." } ],
  "total": 47,
  "page": 1,
  "pageSize": 10,
  "totalPages": 5
}
```

---

## Enumerations

### `Role` (`com.replan.employee.enums.Role`)
Employee role — the only two roles that exist in this system (there is **no `ADMIN` role**).
- `OFFICER`
- `COMMITTEE_HEAD`

### `CaseStatus` (`com.replan.cases.enums.CaseStatus`)
- `SUBMITTED`
- `UNDER_REVIEW`
- `NEED_MORE_INFORMATION`
- `APPROVED`
- `REJECTED`
- `CANCELLED`

Derived constant groups used in business logic:
- `ACTIVE = [SUBMITTED, UNDER_REVIEW, NEED_MORE_INFORMATION]`
- `CANCELLABLE = [SUBMITTED, UNDER_REVIEW]` (mobile cancel only — `NEED_MORE_INFORMATION` is deliberately excluded)

### `CasePriority`
- `LOW`
- `MEDIUM`
- `HIGH`

### `DecisionType`
- `APPROVED`
- `REJECTED`
- `NEED_MORE_INFORMATION`

### `DocumentStatus`
- `PENDING`
- `VERIFIED`
- `REJECTED`

### `HardshipType`
- `JOB_LOSS`
- `SALARY_REDUCTION`
- `MEDICAL_EXPENSES`
- `BUSINESS_LOSS`
- `DIVORCE`
- `DEATH_IN_FAMILY`
- `HIGH_COST_OF_LIVING`
- `OTHER`

### `RestructuringType`
- `FAST_PAY`
- `EASY_PAY`

### `AccountType` (`com.replan.customer.enums.AccountType`)
- `CURRENT`
- `SAVINGS`

### `LoanType` (`com.replan.loan.enums.LoanType`)
- `PERSONAL`
- `BUSINESS`
- `EDUCATION`
- `OTHER`

### `LoanStatus` (`com.replan.loan.enums.LoanStatus`)
- `ACTIVE`
- `CLOSED`
- `RESTRUCTURED`
- `OTHER`

### Mobile-facing status vocabulary (`MobileStatusMapper.applicationStatus`)
`GET /trackRestructureRequest` maps the internal `CaseStatus` to this customer-facing string set:

| `CaseStatus` | Mobile `applicationStatus` |
|---|---|
| `SUBMITTED` | `submitted` |
| `UNDER_REVIEW` | `under_review` |
| `NEED_MORE_INFORMATION` | `additional_information_required` |
| `APPROVED` | `approved` |
| `REJECTED` | `rejected` |
| `CANCELLED` | `cancelled` |

---

## Entities (for context)

Not exposed directly over HTTP, but their fields explain where response DTO values originate.

### `Employee` (table `employee`)
`id`, `fullName` (NOT NULL), `email` (NOT NULL, UNIQUE), `password` (BCrypt hash, NOT NULL), `phone`, `branch`, `jobTitle`, `profilePhoto`, `role` (NOT NULL, enum string), `assignedCases` (`List<LoanCase>`), `createdAt` (set on insert).

### `Customer` (table `customers`)
`id`, `fullName` (NOT NULL), `nationalId` (NOT NULL, UNIQUE), `birthDate`, `employer`, `monthlySalary`, `netSalary`, `email`, `phone`, `monthlySpending` (demo-only, mobile dashboard), `createdAt`, `loans`, `cases`, `accounts`.

### `CustomerAccount` (table `customer_accounts`)
`id`, `customer` (NOT NULL FK), `name` (NOT NULL), `maskedNumber` (NOT NULL), `balance` (NOT NULL), `availableBalance` (nullable — treat as `= balance` when unset), `currency` (NOT NULL, default `"JOD"`), `type` (NOT NULL, `AccountType`).

### `Loan` (table `loans`)
`id`, `customer` (NOT NULL FK), `accountNumber` (NOT NULL, UNIQUE), `loanType` (NOT NULL), `originalAmount` (NOT NULL), `remainingBalance` (NOT NULL), `currentInstallment` (NOT NULL), `interestRate` (NOT NULL), `termMonths` (NOT NULL), `startDate`, `maturityDate`, `status` (NOT NULL, default `ACTIVE`), `createdAt`.

### `LoanCase` (table `cases`)
`id`, `applicationNumber` (NOT NULL, UNIQUE), `customer` (NOT NULL FK), `loan` (NOT NULL FK), `assignedOfficer` (nullable FK), `status` (NOT NULL), `priority` (NOT NULL), `restructuringType` (nullable), `createdAt`, `updatedAt`, `restructuringOrder` (1:1), `documents` (1:N), `notes` (1:N, ordered by `createdAt, id`), `restructuringScenarios` (1:N), `decision` (1:1).

### `Decision` (table `decisions`)
`id`, `loanCase` (NOT NULL, UNIQUE FK — one decision per case), `decidedBy` (FK), `selectedScenario` (nullable FK), `decisionType` (NOT NULL), `notes`, `committeeName`, `decidedAt`.

### `Document` (table `documents`)
`id`, `loanCase` (NOT NULL FK), `name` (NOT NULL), `status` (NOT NULL, default `PENDING`), `storageKey`, `createdAt`.

### `CaseNote` (table `case_notes`)
`id`, `loanCase` (NOT NULL FK), `author` (NOT NULL FK), `content` (NOT NULL), `createdAt`, `updatedAt` (only set once edited).

### `RestructuringOrder` (table `restructuring_orders`)
`id`, `loanCase` (NOT NULL, UNIQUE FK), `requestedInstallment` (NOT NULL), `currentTermMonths` (NOT NULL), `requestedTermMonths` (NOT NULL), `restructureType` (NOT NULL, free text), `hardshipType` (NOT NULL), `reasonText` (NOT NULL), `createdAt`.

### `RestructuringScenario` (table `restructuring_scenarios`)
`id`, `loanCase` (NOT NULL FK), `name` (NOT NULL), `monthlyInstallment` (NOT NULL), `loanDurationMonths` (NOT NULL), `loanEndDate` (NOT NULL), `totalInterest` (NOT NULL), `totalPayment` (NOT NULL), `feasible` (NOT NULL), `notes`.
