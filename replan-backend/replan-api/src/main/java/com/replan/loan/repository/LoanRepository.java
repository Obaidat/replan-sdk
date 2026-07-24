package com.replan.loan.repository;

import com.replan.loan.Loan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    //Optional<Loan> findByIdAndCustomerId(Long id, Long customerId);

    // Legacy rows from before Loan.status existed — see LoanStatusBackfillRunner.
    List<Loan> findByStatusIsNull();
}