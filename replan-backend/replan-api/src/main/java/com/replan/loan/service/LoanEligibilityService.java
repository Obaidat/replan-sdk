package com.replan.loan.service;

import com.replan.cases.enums.CaseStatus;
import com.replan.loan.Loan;
import com.replan.loan.enums.LoanStatus;
import com.replan.loan.repository.LoanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Owns the loan.status write path. Every point in the restructuring workflow
 * that changes a case's status — creation, decision, cancellation, etc. —
 * must call {@link #syncFromCaseStatus} so the stored status stays correct.
 * GET /loans/details/{id} and the committee's case detail view simply read
 * loan.getStatus() rather than deriving it from case history at request time.
 */
@Component
@RequiredArgsConstructor
public class LoanEligibilityService {

    private final LoanRepository loanRepository;

    public boolean isEligibleForRestructuring(Loan loan) {
        return loan.getStatus() == LoanStatus.eligible_for_restructuring;
    }

    public void syncFromCaseStatus(Loan loan, CaseStatus caseStatus) {
        loan.setStatus(LoanStatus.from(caseStatus));
        loanRepository.save(loan);
    }
}
