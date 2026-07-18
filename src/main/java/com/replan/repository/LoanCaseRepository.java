package com.replan.repository;

import com.replan.model.LoanCase;
import com.replan.model.enums.CasePriority;
import com.replan.model.enums.CaseStatus;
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
        LEFT JOIN FETCH c.loan
        LEFT JOIN FETCH c.aiAssessment
        LEFT JOIN FETCH c.restructuringOrder
        WHERE c.status IN :statuses
          AND (:search IS NULL OR LOWER(c.customer.fullName) LIKE :search
               OR LOWER(c.applicationNumber) LIKE :search)
          AND (:priority IS NULL OR c.priority = :priority)
          AND (:status IS NULL OR c.status = :status)
        ORDER BY
          CASE c.priority WHEN 'HIGH' THEN 0 WHEN 'MEDIUM' THEN 1 ELSE 2 END,
          c.createdAt DESC
        """)
    Page<LoanCase> findActiveCases(
            @Param("statuses") List<CaseStatus> statuses,
            @Param("search") String search,
            @Param("priority") CasePriority priority,
            @Param("status") CaseStatus status,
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
            @Param("decisionType") com.replan.model.enums.DecisionType decisionType,
            Pageable pageable);

    long countByStatusIn(List<CaseStatus> statuses);

    @Query("SELECT COUNT(c) FROM LoanCase c WHERE c.status IN :statuses AND c.decision IS NOT NULL")
    long countAwaitingDecision(@Param("statuses") List<CaseStatus> statuses);
}
