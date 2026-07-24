package com.replan.loan.enums;

import com.replan.cases.enums.CaseStatus;

public enum LoanStatus {
    eligible_for_restructuring,
    under_review,
    not_eligible;

    // Maps a case's lifecycle status to the loan-level status that gets
    // persisted on Loan.status whenever the case changes — see
    // LoanEligibilityService.syncFromCaseStatus.
    public static LoanStatus from(CaseStatus caseStatus) {
        if (caseStatus == null) return eligible_for_restructuring;
        return switch (caseStatus) {
            case APPROVED, REJECTED -> not_eligible;
            case SUBMITTED, UNDER_REVIEW, NEED_MORE_INFORMATION -> under_review;
            // A cancelled request leaves the loan as if it never had a case.
            case CANCELLED -> eligible_for_restructuring;
        };
    }
}
