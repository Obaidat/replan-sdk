package com.replan.web.repository;

import com.replan.web.model.LoanCase;
import com.replan.web.model.enums.CasePriority;
import com.replan.web.model.enums.CaseStatus;
import com.replan.web.model.enums.DecisionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LoanCaseRepository extends JpaRepository<LoanCase, Long> {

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

    @Query("SELECT COUNT(c) FROM LoanCase c WHERE c.status IN :statuses AND c.decision IS NOT NULL")
    long countAwaitingDecision(@Param("statuses") List<CaseStatus> statuses);
}
