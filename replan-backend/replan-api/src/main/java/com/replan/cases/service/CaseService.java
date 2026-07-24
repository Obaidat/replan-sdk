package com.replan.cases.service;

import com.replan.cases.enums.HardshipType;
import com.replan.cases.service.DocumentUrlService;
import com.replan.common.PagedResponse;

import com.replan.ai.model.RestructuringScenario;
import com.replan.ai.repository.RestructuringScenarioRepository;
import com.replan.common.ReferenceNumberGenerator;
import com.replan.cases.dto.request.CaseRequest;
import com.replan.cases.dto.request.DecisionRequest;
import com.replan.cases.dto.request.NoteRequest;
import com.replan.cases.dto.request.UpdateCaseRequest;
import com.replan.cases.dto.response.*;
import com.replan.common.ResourceNotFoundException;
import com.replan.cases.*;
import com.replan.customer.*;
import com.replan.loan.*;
import com.replan.employee.*;
import com.replan.cases.enums.CasePriority;
import com.replan.cases.enums.CaseStatus;
import com.replan.employee.enums.Role;
import com.replan.cases.repository.*;
import com.replan.customer.repository.*;
import com.replan.loan.repository.*;
import com.replan.loan.service.LoanEligibilityService;
import com.replan.employee.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CaseService {

    private final CustomerRepository customerRepository;
    private final LoanRepository loanRepository;
    private final LoanCaseRepository caseRepository;
    private final CaseNoteRepository noteRepository;
    private final DecisionRepository decisionRepository;
    private final EmployeeRepository employeeRepository;
    private final RestructuringScenarioRepository scenarioRepository;
    private final DocumentUrlService documentUrlService;
    private final ReferenceNumberGenerator referenceNumberGenerator;
    private final LoanEligibilityService loanEligibilityService;

    private static final List<CaseStatus> ACTIVE_STATUSES = CaseStatus.ACTIVE;

    @Transactional(readOnly = true)
    public CaseStatsResponse getStats() {
        long total = caseRepository.countByStatusIn(ACTIVE_STATUSES);
        long awaitingDecision = caseRepository.countAwaitingDecision(ACTIVE_STATUSES);
        return CaseStatsResponse.builder()
                .totalOpen(total)
                .awaitingDecision(awaitingDecision)
                .build();
    }

    private static final List<String> SORTABLE_FIELDS =
            List.of("priority", "submittedDate", "loanAmount");
    private static final String DEFAULT_SORT_BY = "priority";

    @Transactional(readOnly = true)
    public PagedResponse<CaseListItemResponse> listCases(
            String search, String priority, String status,
            String sortBy, Boolean sortDescending, int page, int pageSize) {

        CasePriority priorityEnum = priority != null && !priority.isBlank()
                ? CasePriority.valueOf(priority.toUpperCase()) : null;
        CaseStatus statusEnum = status != null && !status.isBlank()
                ? CaseStatus.valueOf(status.toUpperCase()) : null;

        String searchParam = (search != null && !search.isBlank())
                ? "%" + search.trim().toLowerCase() + "%" : null;

        String sortByParam = (sortBy != null && SORTABLE_FIELDS.contains(sortBy))
                ? sortBy : DEFAULT_SORT_BY;
        // Descending is the default for every key, matching the ordering the
        // list had before sorting was honoured server-side.
        String sortDirection = Boolean.FALSE.equals(sortDescending) ? "asc" : "desc";

        Page<LoanCase> result = caseRepository.findActiveCases(
                ACTIVE_STATUSES,
                searchParam,
                priorityEnum,
                statusEnum,
                sortByParam,
                sortDirection,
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

        return CaseDetailResponse.from(loanCase, documentUrlService::resolveFileUrl);
    }

    @Transactional
    public CaseDetailResponse addCase(CaseRequest request) {

        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Customer", request.getCustomerId()));

        Loan loan = loanRepository.findById(request.getLoanId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Loan", request.getLoanId()));

        Employee officer = null;

        if (request.getAssignedOfficerId() != null) {
            officer = employeeRepository.findById(request.getAssignedOfficerId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Employee",
                                    request.getAssignedOfficerId()));
        }

        LoanCase loanCase = LoanCase.builder()
                .applicationNumber(referenceNumberGenerator.temporary())
                .customer(customer)
                .loan(loan)
                .assignedOfficer(officer)
                .status(request.getStatus())
                .priority(request.getPriority())
                .restructuringType(request.getRestructuringType())
                .build();

        // IDENTITY strategy: id only exists after this first insert, so the
        // real application number (which embeds the id) is applied next.
        caseRepository.save(loanCase);
        loanCase.setApplicationNumber(referenceNumberGenerator.forId("APP", loanCase.getId()));

        // A restructuring order previously wasn't created here at all, so
        // committee decisions on manually-opened cases (see submitDecision)
        // silently had nowhere to persist the requested installment. This
        // form doesn't collect hardship/reason detail, so it's seeded with
        // sensible defaults from the loan itself and can be edited later.
        if (loanCase.getRestructuringOrder() == null) {
            RestructuringOrder order = RestructuringOrder.builder()
                    .loanCase(loanCase)
                    .requestedInstallment(loan.getCurrentInstallment())
                    .currentTermMonths(loan.getTermMonths())
                    .requestedTermMonths(loan.getTermMonths())
                    .restructureType(request.getRestructuringType() != null
                            ? request.getRestructuringType().name() : "Not specified")
                    .hardshipType(com.replan.cases.enums.HardshipType.OTHER)
                    .reasonText("Case opened manually" + (officer != null
                            ? " by " + officer.getFullName() : "") + "; reason not yet collected.")
                    .build();
            loanCase.setRestructuringOrder(order);
        }

        caseRepository.save(loanCase);
        loanEligibilityService.syncFromCaseStatus(loan, loanCase.getStatus());

        return CaseDetailResponse.from(
                loanCase,
                documentUrlService::resolveFileUrl
        );
    }

    @Transactional
    public CaseDetailResponse updateCase(Long id, UpdateCaseRequest request) {
        LoanCase loanCase = caseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Case", id));

        if (request.getStatus() != null) loanCase.setStatus(request.getStatus());
        if (request.getPriority() != null) loanCase.setPriority(request.getPriority());

        caseRepository.save(loanCase);
        if (request.getStatus() != null) {
            loanEligibilityService.syncFromCaseStatus(loanCase.getLoan(), loanCase.getStatus());
        }
        return CaseDetailResponse.from(loanCase, documentUrlService::resolveFileUrl);
    }

    @Transactional
    public DecisionResponse submitDecision(Long id, DecisionRequest request, String officerEmail) {
        LoanCase loanCase = caseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Case", id));

        Employee officer = employeeRepository.findByEmail(officerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Employee with email " + officerEmail));

        // Update case status based on decision
        CaseStatus newStatus = switch (request.getDecisionType()) {
            case APPROVED -> CaseStatus.APPROVED;
            case REJECTED -> CaseStatus.REJECTED;
            case NEED_MORE_INFORMATION -> CaseStatus.NEED_MORE_INFORMATION;
        };
        loanCase.setStatus(newStatus);
        loanEligibilityService.syncFromCaseStatus(loanCase.getLoan(), newStatus);

        // Persist the (possibly committee-edited) installment from Loan
        // Information against the case's restructuring order.
        RestructuringOrder order = loanCase.getRestructuringOrder();
        if (order != null) {
            order.setRequestedInstallment(request.getRequestedInstallment());
        }

        // Resolve the scenario the committee member had selected, if any,
        // making sure it actually belongs to this case.
        RestructuringScenario selectedScenario = null;
        if (request.getSelectedScenarioId() != null) {
            selectedScenario = scenarioRepository.findById(request.getSelectedScenarioId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Restructuring scenario", request.getSelectedScenarioId()));
            if (!selectedScenario.getLoanCase().getId().equals(loanCase.getId())) {
                throw new ResourceNotFoundException("Restructuring scenario", request.getSelectedScenarioId());
            }
        }

        // Remove existing decision if any. Flushed immediately: case_id is
        // unique on decisions, and without a flush here Hibernate's default
        // insert-before-delete action ordering can try to insert the new
        // decision row while the old one (same case_id) still exists.
        if (loanCase.getDecision() != null) {
            decisionRepository.delete(loanCase.getDecision());
            decisionRepository.flush();
        }

        Decision decision = Decision.builder()
                .loanCase(loanCase)
                .decidedBy(officer)
                .decisionType(request.getDecisionType())
                .notes(request.getNotes())
                // Derived server-side from the authenticated session rather
                // than accepted as client-supplied free text.
                .committeeName(deriveCommitteeName(officer))
                .selectedScenario(selectedScenario)
                .decidedAt(LocalDateTime.now())
                .build();

        decisionRepository.save(decision);
        loanCase.setDecision(decision);
        caseRepository.save(loanCase);

        return DecisionResponse.from(decision);
    }

    private String deriveCommitteeName(Employee officer) {
        if (officer.getRole() != Role.COMMITTEE_HEAD) {
            return null;
        }
        String branch = officer.getBranch();
        return (branch != null && !branch.isBlank() ? branch : "Head Office") + " Committee";
    }

    @Transactional
    public NoteResponse addNote(Long id, NoteRequest request, String officerEmail) {
        LoanCase loanCase = caseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Case", id));

        Employee author = employeeRepository.findByEmail(officerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Employee with email " + officerEmail));

        CaseNote note = CaseNote.builder()
                .loanCase(loanCase)
                .author(author)
                .content(request.getContent())
                .build();

        noteRepository.save(note);

        // A note is the signal that a specialist has actually started
        // looking at a customer self-service submission — surfaced to the
        // mobile app as the application moving from "submitted" to
        // "under_review" (see GET /trackRestructureRequest).
        if (loanCase.getStatus() == CaseStatus.SUBMITTED) {
            loanCase.setStatus(CaseStatus.UNDER_REVIEW);
            caseRepository.save(loanCase);
        }

        return NoteResponse.from(note);
    }

    @Transactional(readOnly = true)
    public List<NoteResponse> getNotes(Long id) {
        if (!caseRepository.existsById(id)) {
            throw new ResourceNotFoundException("Case", id);
        }
        return noteRepository.findByLoanCaseIdOrderByCreatedAtAscIdAsc(id).stream()
                .map(NoteResponse::from)
                .toList();
    }

    @Transactional
    public NoteResponse updateNote(Long caseId, Long noteId, NoteRequest request) {
        CaseNote note = noteRepository.findByIdAndLoanCaseId(noteId, caseId)
                .orElseThrow(() -> new ResourceNotFoundException("Note", noteId));

        note.setContent(request.getContent());
        // Flushed so @PreUpdate has stamped updatedAt before the response is
        // built from the entity.
        noteRepository.saveAndFlush(note);
        return NoteResponse.from(note);
    }

    @Transactional
    public void deleteNote(Long caseId, Long noteId) {
        CaseNote note = noteRepository.findByIdAndLoanCaseId(noteId, caseId)
                .orElseThrow(() -> new ResourceNotFoundException("Note", noteId));
        noteRepository.delete(note);
    }

    /**
     * Undoes a committee decision: the decision record is removed and the
     * case is put back into the active pipeline as UNDER_REVIEW, so it drops
     * out of History and reappears on the Cases page.
     */
    @Transactional
    public CaseDetailResponse cancelDecision(Long id) {
        LoanCase loanCase = caseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Case", id));

        Decision decision = loanCase.getDecision() != null
                ? loanCase.getDecision()
                : decisionRepository.findByLoanCaseId(id).orElse(null);

        if (decision == null) {
            throw new IllegalArgumentException("Case " + id + " has no decision to cancel.");
        }

        loanCase.setDecision(null);
        loanCase.setStatus(CaseStatus.UNDER_REVIEW);
        loanEligibilityService.syncFromCaseStatus(loanCase.getLoan(), CaseStatus.UNDER_REVIEW);

        decisionRepository.delete(decision);
        decisionRepository.flush();
        caseRepository.saveAndFlush(loanCase);

        return CaseDetailResponse.from(loanCase, documentUrlService::resolveFileUrl);
    }
}
