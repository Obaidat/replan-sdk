package com.replan.repository;

import com.replan.model.CaseNote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CaseNoteRepository extends JpaRepository<CaseNote, Long> {
    List<CaseNote> findByLoanCaseIdOrderByCreatedAtDesc(Long caseId);
}
