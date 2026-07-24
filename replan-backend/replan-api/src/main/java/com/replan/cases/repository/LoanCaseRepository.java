package com.replan.cases.repository;

import com.replan.cases.Decision;

import com.replan.cases.LoanCase;
import com.replan.cases.enums.CasePriority;
import com.replan.cases.enums.CaseStatus;
import com.replan.cases.enums.DecisionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LoanCaseRepository extends JpaRepository<LoanCase, Long> {

    // Mobile: is there already an open restructuring case/request against
    // this loan? Drives GET /loans/details/{id}'s eligibility status and
    // POST /requestRestructure's 409 check.
    boolean existsByLoanIdAndStatusIn(Long loanId, List<CaseStatus> statuses);

    // Mobile: a customer's self-service "restructuring request" is a
    // LoanCase, and its human-readable reference (applicationNumber) is
    // what the mobile app calls requestId (see BACKEND_REQUIREMENTS.md
    // Features 4/6/7/8/9).
    Optional<LoanCase> findByApplicationNumber(String applicationNumber);

    // Active cases: SUBMITTED, UNDER_REVIEW, NEED_MORE_INFORMATION
    @Query("""
        SELECT c FROM LoanCase c
        LEFT JOIN FETCH c.customer
        LEFT JOIN FETCH c.loan l
        LEFT JOIN FETCH c.restructuringOrder
        WHERE c.status IN :statuses
          AND (:search IS NULL OR LOWER(c.customer.fullName) LIKE :search
               OR LOWER(c.applicationNumber) LIKE :search)
          AND (:priority IS NULL OR c.priority = :priority)
          AND (:status IS NULL OR c.status = :status)
        ORDER BY
          CASE
            WHEN :sortBy <> 'priority' THEN 0
            WHEN :sortDirection = 'asc'
                THEN (CASE c.priority WHEN 'HIGH' THEN 2 WHEN 'MEDIUM' THEN 1 ELSE 0 END)
            ELSE (CASE c.priority WHEN 'HIGH' THEN 0 WHEN 'MEDIUM' THEN 1 ELSE 2 END)
          END ASC,
          CASE WHEN :sortBy = 'loanAmount' AND :sortDirection = 'asc'
               THEN l.remainingBalance ELSE NULL END ASC,
          CASE WHEN :sortBy = 'loanAmount' AND :sortDirection <> 'asc'
               THEN l.remainingBalance ELSE NULL END DESC,
          CASE WHEN :sortBy = 'submittedDate' AND :sortDirection = 'asc'
               THEN c.createdAt ELSE NULL END ASC,
          CASE WHEN :sortBy = 'submittedDate' AND :sortDirection <> 'asc'
               THEN c.createdAt ELSE NULL END DESC,
          c.createdAt DESC
        """)
    Page<LoanCase> findActiveCases(
            @Param("statuses") List<CaseStatus> statuses,
            @Param("search") String search,
            @Param("priority") CasePriority priority,
            @Param("status") CaseStatus status,
            @Param("sortBy") String sortBy,
            @Param("sortDirection") String sortDirection,
            Pageable pageable);

    // History: APPROVED, REJECTED
    @Query("""
        SELECT c FROM LoanCase c
        LEFT JOIN FETCH c.customer
        LEFT JOIN FETCH c.loan
        LEFT JOIN FETCH c.decision d
        LEFT JOIN FETCH d.decidedBy
        WHERE c.status IN :statuses
          AND (:search IS NULL OR LOWER(c.customer.fullName) LIKE :search
               OR LOWER(c.applicationNumber) LIKE :search)
          AND (:decisionType IS NULL OR c.decision.decisionType = :decisionType)
        ORDER BY c.updatedAt DESC
        """)
    Page<LoanCase> findHistoryCases(
            @Param("statuses") List<CaseStatus> statuses,
            @Param("search") String search,
            @Param("decisionType") DecisionType decisionType,
            Pageable pageable);

    long countByStatusIn(List<CaseStatus> statuses);

    // Active cases with no decision yet — a case that already went through
    // one decision round (e.g. NEED_MORE_INFORMATION) has a Decision row
    // but is still "active", so this must exclude it, not require it.
    @Query("SELECT COUNT(c) FROM LoanCase c WHERE c.status IN :statuses AND c.decision IS NULL")
    long countAwaitingDecision(@Param("statuses") List<CaseStatus> statuses);
}
