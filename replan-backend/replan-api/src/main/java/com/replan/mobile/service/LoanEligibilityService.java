package com.replan.mobile.service;

import com.replan.loan.Loan;
import com.replan.cases.enums.CaseStatus;
import com.replan.loan.enums.LoanStatus;
import com.replan.cases.repository.LoanCaseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Shared restructuring-eligibility logic for a loan, used by both
 * GET /loans/details/{id} (the status field) and POST /requestRestructure
 * (the 409 eligibility check) so the rule lives in exactly one place.
 */
@Component
@RequiredArgsConstructor
public class LoanEligibilityService {

    private final LoanCaseRepository loanCaseRepository;

    public boolean hasOpenCase(Long loanId) {
        return loanCaseRepository.existsByLoanIdAndStatusIn(loanId, CaseStatus.ACTIVE);
    }

    public boolean isEligibleForRestructuring(Loan loan) {
        return loan.getStatus() == LoanStatus.ACTIVE && !hasOpenCase(loan.getId());
    }

    /** eligible_for_restructuring | under_review | not_eligible (extension beyond the documented two). */
    public String restructuringStatus(Loan loan) {
        if (hasOpenCase(loan.getId())) return "under_review";
        return loan.getStatus() == LoanStatus.ACTIVE ? "eligible_for_restructuring" : "not_eligible";
    }
}
