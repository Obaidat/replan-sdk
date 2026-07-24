package com.replan.config;

import com.replan.cases.repository.LoanCaseRepository;
import com.replan.loan.Loan;
import com.replan.loan.enums.LoanStatus;
import com.replan.loan.repository.LoanRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * One-time backfill for loans persisted before Loan.status existed (the
 * column is added additively by ddl-auto=update, so pre-existing rows come
 * back with a null status). Each affected loan's status is derived from its
 * most recent case, if any, matching the same CaseStatus -> LoanStatus rule
 * applied going forward on every case create/decide/cancel.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class LoanStatusBackfillRunner implements CommandLineRunner {

    private final LoanRepository loanRepository;
    private final LoanCaseRepository caseRepository;

    @Override
    @Transactional
    public void run(String... args) {
        var loansMissingStatus = loanRepository.findByStatusIsNull();
        if (loansMissingStatus.isEmpty()) {
            return;
        }

        log.info("Backfilling status for {} loan(s) with no persisted status...", loansMissingStatus.size());
        for (Loan loan : loansMissingStatus) {
            LoanStatus status = caseRepository.findFirstByLoanIdOrderByCreatedAtDescIdDesc(loan.getId())
                    .map(loanCase -> LoanStatus.from(loanCase.getStatus()))
                    .orElse(LoanStatus.eligible_for_restructuring);
            loan.setStatus(status);
        }
        loanRepository.saveAll(loansMissingStatus);
    }
}
