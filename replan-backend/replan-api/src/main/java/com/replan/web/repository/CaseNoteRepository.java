package com.replan.web.repository;

import com.replan.web.model.CaseNote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CaseNoteRepository extends JpaRepository<CaseNote, Long> {
    List<CaseNote> findByLoanCaseIdOrderByCreatedAtDesc(Long caseId);

    // Oldest first — the order the Case Details page renders notes in, with
    // the most recently added note at the end of the list.
    List<CaseNote> findByLoanCaseIdOrderByCreatedAtAscIdAsc(Long caseId);

    // Scopes a note lookup to its case so /cases/{id}/notes/{noteId} can
    // never reach a note belonging to a different case.
    Optional<CaseNote> findByIdAndLoanCaseId(Long id, Long caseId);
}
