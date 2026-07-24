// Enums mirroring the Flutter `core/constants/app_enums.dart` verbatim.
// Each value carries the exact wire value the future Spring Boot API will
// use, so models can serialize/deserialize without guessing casing.

export const DecisionType = {
  APPROVED: 'APPROVED',
  REJECTED: 'REJECTED',
  NEED_MORE_INFORMATION: 'NEED_MORE_INFORMATION',
};

// A case only ever lives in one of these three states while it's part of
// the active Cases pipeline (GET /cases / GET /cases/{id} only ever return
// cases in com.replan.cases.enums.CaseStatus.ACTIVE: SUBMITTED,
// UNDER_REVIEW, NEED_MORE_INFORMATION). SUBMITTED is a customer
// self-service request (mobile) not yet picked up by a committee member.
// Once a committee decision is APPROVED or REJECTED, the case leaves the
// Cases list entirely, so CaseStatus never needs to represent a terminal
// outcome here.
export const CaseStatus = {
  SUBMITTED: 'SUBMITTED',
  UNDER_REVIEW: 'UNDER_REVIEW',
  NEED_MORE_INFORMATION: 'NEED_MORE_INFORMATION',
};

export const CasePriority = {
  LOW: 'LOW',
  MEDIUM: 'MEDIUM',
  HIGH: 'HIGH',
};

export const LoanType = {
  PERSONAL: 'PERSONAL',
  BUSINESS: 'BUSINESS',
  EDUCATION: 'EDUCATION',
  OTHER: 'OTHER',
};

export const LoanStatus = {
  ACTIVE: 'ACTIVE',
  CLOSED: 'CLOSED',
  RESTRUCTURED: 'RESTRUCTURED',
  OTHER: 'OTHER',
};

export const DocumentStatus = {
  PENDING: 'PENDING',
  VERIFIED: 'VERIFIED',
  REJECTED: 'REJECTED',
};

export const HardshipType = {
  JOB_LOSS: 'JOB_LOSS',
  SALARY_REDUCTION: 'SALARY_REDUCTION',
  MEDICAL_EXPENSES: 'MEDICAL_EXPENSES',
  BUSINESS_LOSS: 'BUSINESS_LOSS',
  DIVORCE: 'DIVORCE',
  DEATH_IN_FAMILY: 'DEATH_IN_FAMILY',
  HIGH_COST_OF_LIVING: 'HIGH_COST_OF_LIVING',
  OTHER: 'OTHER',
};

export const RestructuringType = {
  FAST_PAY: 'FAST_PAY',
  EASY_PAY: 'EASY_PAY',
};

export const Role = {
  OFFICER: 'OFFICER',
  COMMITTEE_HEAD: 'COMMITTEE_HEAD',
};

// Client-side sort/filter capabilities (not documented API query params —
// see features/applications/models/casesQuery.js and
// features/history/models/historyQuery.js).
export const CasesSortBy = {
  PRIORITY: 'priority',
  SUBMITTED_DATE: 'submittedDate',
  LOAN_AMOUNT: 'loanAmount',
};

export const HistoryDateRange = {
  LAST_30_DAYS: 'last30Days',
  LAST_90_DAYS: 'last90Days',
  LAST_6_MONTHS: 'last6Months',
  ALL_TIME: 'allTime',
};

export const HistorySortBy = {
  DECIDED_AT_DESC: 'decidedAtDesc',
  DECIDED_AT_ASC: 'decidedAtAsc',
};
