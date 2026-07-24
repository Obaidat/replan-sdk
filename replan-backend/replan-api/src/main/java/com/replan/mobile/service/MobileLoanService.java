package com.replan.mobile.service;

import com.replan.mobile.dto.response.LoanDetailsResponse;
import com.replan.mobile.exception.MobileForbiddenException;
import com.replan.mobile.util.LoanDisplayNames;
import com.replan.mobile.util.MobileConstants;
import com.replan.common.ResourceNotFoundException;
import com.replan.customer.Customer;
import com.replan.loan.Loan;
import com.replan.loan.repository.LoanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class MobileLoanService {

    private final LoanRepository loanRepository;
    private final LoanEligibilityService eligibilityService;

    @Transactional(readOnly = true)
    public LoanDetailsResponse getLoanDetails(Customer customer, Long loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan", loanId));

        if (!loan.getCustomer().getId().equals(customer.getId())) {
            throw new MobileForbiddenException("This loan does not belong to the authenticated customer.");
        }

        return LoanDetailsResponse.builder()
                .id(String.valueOf(loan.getId()))
                .name(LoanDisplayNames.of(loan))
                .status(eligibilityService.restructuringStatus(loan))
                .remainingBalance(loan.getRemainingBalance())
                .originalLoanAmount(loan.getOriginalAmount())
                .interestRate(loan.getInterestRate())
                .monthlyPayment(loan.getCurrentInstallment())
                .remainingTermMonths(remainingTermMonths(loan))
                .nextPaymentDate(nextPaymentDate(loan))
                .loanStartDate(loan.getStartDate())
                .currency(MobileConstants.CURRENCY)
                .build();
    }

    private Integer remainingTermMonths(Loan loan) {
        LocalDate maturity = loan.getMaturityDate();
        if (maturity == null) return loan.getTermMonths() != null ? loan.getTermMonths() : 0;
        long months = ChronoUnit.MONTHS.between(LocalDate.now(), maturity);
        return (int) Math.max(0, months);
    }

    // No "next payment date" is stored on Loan — derived by assuming a
    // fixed monthly billing cycle anchored to the loan's start date.
    private LocalDate nextPaymentDate(Loan loan) {
        LocalDate start = loan.getStartDate();
        LocalDate today = LocalDate.now();
        if (start == null) return today.plusMonths(1);
        if (start.isAfter(today)) return start;

        long monthsElapsed = ChronoUnit.MONTHS.between(start, today);
        LocalDate next = start.plusMonths(monthsElapsed);
        if (!next.isAfter(today)) next = next.plusMonths(1);

        LocalDate maturity = loan.getMaturityDate();
        return (maturity != null && next.isAfter(maturity)) ? maturity : next;
    }
}
