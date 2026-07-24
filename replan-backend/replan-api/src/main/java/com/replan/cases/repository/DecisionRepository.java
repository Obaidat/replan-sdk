package com.replan.cases.repository;

import com.replan.cases.Decision;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DecisionRepository extends JpaRepository<Decision, Long> {
    Optional<Decision> findByLoanCaseId(Long caseId);
}
