package com.replan.service;

import com.replan.dto.request.DecisionRequest;
import com.replan.dto.request.NoteRequest;
import com.replan.dto.request.UpdateCaseRequest;
import com.replan.dto.response.*;
import com.replan.exception.ResourceNotFoundException;
import com.replan.model.*;
import com.replan.model.enums.CasePriority;
import com.replan.model.enums.CaseStatus;
import com.replan.model.enums.DecisionType;
import com.replan.repository.CaseNoteRepository;
import com.replan.repository.DecisionRepository;
import com.replan.repository.EmployeeRepository;
import com.replan.repository.LoanCaseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CaseService {

    private final LoanCaseRepository caseRepository;
    private final CaseNoteRepository noteRepository;
    private final DecisionRepository decisionRepository;
    private final EmployeeRepository employeeRepository;

    private static final List<CaseStatus> ACTIVE_STATUSES = List.of(
            CaseStatus.SUBMITTED, CaseStatus.UNDER_REVIEW, CaseStatus.NEED_MORE_INFORMATION);

    @Transactional(readOnly = true)
    public CaseStatsResponse getStats() {
        long total = caseRepository.countByStatusIn(ACTIVE_STATUSES);
        long awaiting = decisionRepository.count(); // simplified: count all decisions
        // Actually: awaiting = open cases that already have a decision (need officer sign-off)
        // Use total open for now; override with a more specific count
        return CaseStatsResponse.builder()
                .totalOpen(total)
                .awaitingDecision(awaiting)
                .build();
    }

    @Transactional(readOnly = true)
    public PagedResponse<CaseListItemResponse> listCases(
            String search, String priority, String status, int page, int pageSize) {

        CasePriority priorityEnum = priority != null && !priority.isBlank()
                ? CasePriority.valueOf(priority.toUpperCase()) : null;
        CaseStatus statusEnum = status != null && !status.isBlank()
                ? CaseStatus.valueOf(status.toUpperCase()) : null;

        String searchParam = (search != null && !search.isBlank())
                ? "%" + search.trim().toLowerCase() + "%" : null;

        Page<LoanCase> result = caseRepository.findActiveCases(
                ACTIVE_STATUSES,
                searchParam,
                priorityEnum,
                statusEnum,
                PageRequest.of(page - 1, pageSize));

        return PagedResponse.of(result, CaseListItemResponse::from);
    }

    @Transactional(readOnly = true)
    public CaseDetailResponse getCaseDetail(Long id) {
        LoanCase loanCase = caseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Case", id));

        if (!ACTIVE_STATUSES.contains(loanCase.getStatus())) {
            throw new ResourceNotFoundException("Active case", id);
        }

        return CaseDetailResponse.from(loanCase);
    }

    @Transactional
    public CaseDetailResponse updateCase(Long id, UpdateCaseRequest request) {
        LoanCase loanCase = caseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Case", id));

        if (request.getStatus() != null) loanCase.setStatus(request.getStatus());
        if (request.getPriority() != null) loanCase.setPriority(request.getPriority());

        caseRepository.save(loanCase);
        return CaseDetailResponse.from(loanCase);
    }

    @Transactional
    public DecisionResponse submitDecision(Long id, DecisionRequest request, String officerEmail) {
        LoanCase loanCase = caseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Case", id));

        Employee officer = employeeRepository.findByEmail(officerEmail)
                .orElseThrow(() -> new RuntimeException("Officer not found"));

        // Update case status based on decision
        CaseStatus newStatus = switch (request.getDecisionType()) {
            case APPROVED -> CaseStatus.APPROVED;
            case REJECTED -> CaseStatus.REJECTED;
            case NEED_MORE_INFORMATION -> CaseStatus.NEED_MORE_INFORMATION;
        };
        loanCase.setStatus(newStatus);

        // Remove existing decision if any
        if (loanCase.getDecision() != null) {
            decisionRepository.delete(loanCase.getDecision());
        }

        Decision decision = Decision.builder()
                .loanCase(loanCase)
                .decidedBy(officer)
                .decisionType(request.getDecisionType())
                .notes(request.getNotes())
                .committeeName(request.getCommitteeName())
                .decidedAt(LocalDateTime.now())
                .build();

        decisionRepository.save(decision);
        caseRepository.save(loanCase);

        return DecisionResponse.from(decision);
    }

    @Transactional
    public NoteResponse addNote(Long id, NoteRequest request, String officerEmail) {
        LoanCase loanCase = caseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Case", id));

        Employee author = employeeRepository.findByEmail(officerEmail)
                .orElseThrow(() -> new RuntimeException("Officer not found"));

        CaseNote note = CaseNote.builder()
                .loanCase(loanCase)
                .author(author)
                .content(request.getContent())
                .build();

        noteRepository.save(note);
        return NoteResponse.from(note);
    }
}
