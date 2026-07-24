package com.replan.cases.controller;

import com.replan.cases.Decision;
import com.replan.common.PagedResponse;
import com.replan.customer.Customer;
import com.replan.loan.Loan;

import com.replan.cases.dto.request.CaseRequest;
import com.replan.cases.dto.request.DecisionRequest;
import com.replan.cases.dto.request.NoteRequest;
import com.replan.cases.dto.request.UpdateCaseRequest;
import com.replan.cases.dto.response.*;
import com.replan.cases.service.CaseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cases")
@RequiredArgsConstructor
@Tag(name = "Cases", description = "Case review, decision, and note operations for the committee workflow")
public class CaseController {

    private final CaseService caseService;

    @GetMapping("/stats")
    @Operation(summary = "Get open-case counters shown on the cases dashboard")
    public ResponseEntity<CaseStatsResponse> getStats() {
        return ResponseEntity.ok(caseService.getStats());
    }

    @GetMapping
    @Operation(summary = "List active cases", description = "Paginated, filterable list of cases currently under review or awaiting more information.")
    public ResponseEntity<PagedResponse<CaseListItemResponse>> listCases(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String status,
            @Parameter(description = "One of: priority (default), submittedDate, loanAmount. Unknown values fall back to priority.")
            @RequestParam(required = false) String sortBy,
            @Parameter(description = "Sort direction; defaults to descending.")
            @RequestParam(required = false) Boolean sortDescending,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        return ResponseEntity.ok(
                caseService.listCases(search, priority, status, sortBy, sortDescending, page, pageSize));
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get full case detail",
            description = "Returns customer, loan, restructuring order, exactly 3 documents (each with an "
                    + "openable fileUrl), exactly 3 restructuring scenarios (one recommended), notes, and any "
                    + "existing decision. aiAssessment and creditReport are no longer part of this response."
    )
    @ApiResponse(responseCode = "200", description = "Case detail returned")
    @ApiResponse(responseCode = "404", description = "Case not found or not in an active status")
    public ResponseEntity<CaseDetailResponse> getCaseDetail(
            @Parameter(description = "Case id") @PathVariable Long id) {
        return ResponseEntity.ok(caseService.getCaseDetail(id));
    }

    @PostMapping
    @Operation(summary = "Create a new loan case")
    @ApiResponse(responseCode = "200", description = "Case created successfully")
    @ApiResponse(responseCode = "404", description = "Customer, Loan or Officer not found")
    public ResponseEntity<CaseDetailResponse> addCase(
            @Valid @RequestBody CaseRequest request) {

        return ResponseEntity.ok(caseService.addCase(request));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update case status/priority")
    public ResponseEntity<CaseDetailResponse> updateCase(
            @PathVariable Long id,
            @RequestBody UpdateCaseRequest request) {
        return ResponseEntity.ok(caseService.updateCase(id, request));
    }

    @PostMapping("/{id}/decision")
    @Operation(
            summary = "Submit a committee decision on a case",
            description = "Requires requestedInstallment (persisted to the case's restructuring order) and "
                    + "accepts an optional selectedScenarioId (persisted and echoed back so downstream "
                    + "consumers, e.g. the customer-facing mobile app, know which restructuring scenario the "
                    + "decision applied to). committeeName is derived server-side and is not accepted as input."
    )
    @ApiResponse(responseCode = "200", description = "Decision recorded")
    @ApiResponse(responseCode = "400", description = "Validation failed (e.g. missing requestedInstallment)")
    @ApiResponse(responseCode = "404", description = "Case or selected scenario not found")
    public ResponseEntity<DecisionResponse> submitDecision(
            @PathVariable Long id,
            @Valid @RequestBody DecisionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(caseService.submitDecision(id, request, userDetails.getUsername()));
    }

    @PostMapping("/{id}/notes")
    @Operation(summary = "Add a note to a case")
    public ResponseEntity<NoteResponse> addNote(
            @PathVariable Long id,
            @Valid @RequestBody NoteRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(caseService.addNote(id, request, userDetails.getUsername()));
    }

    @DeleteMapping("/{id}/decision")
    @Operation(
            summary = "Cancel the committee decision on a case",
            description = "Removes the recorded decision and returns the case to UNDER_REVIEW, so it leaves "
                    + "History and re-enters the active Cases pipeline."
    )
    @ApiResponse(responseCode = "200", description = "Decision cancelled; case returned to UNDER_REVIEW")
    @ApiResponse(responseCode = "400", description = "Case has no decision to cancel")
    @ApiResponse(responseCode = "404", description = "Case not found")
    public ResponseEntity<CaseDetailResponse> cancelDecision(@PathVariable Long id) {
        return ResponseEntity.ok(caseService.cancelDecision(id));
    }

    @GetMapping("/{id}/notes")
    @Operation(summary = "List a case's notes, oldest first")
    public ResponseEntity<java.util.List<NoteResponse>> listNotes(@PathVariable Long id) {
        return ResponseEntity.ok(caseService.getNotes(id));
    }

    @PutMapping("/{id}/notes/{noteId}")
    @Operation(summary = "Edit an existing note on a case")
    @ApiResponse(responseCode = "200", description = "Note updated")
    @ApiResponse(responseCode = "404", description = "Note not found on this case")
    public ResponseEntity<NoteResponse> updateNote(
            @PathVariable Long id,
            @PathVariable Long noteId,
            @Valid @RequestBody NoteRequest request) {
        return ResponseEntity.ok(caseService.updateNote(id, noteId, request));
    }

    @DeleteMapping("/{id}/notes/{noteId}")
    @Operation(summary = "Delete a note from a case")
    @ApiResponse(responseCode = "204", description = "Note deleted")
    @ApiResponse(responseCode = "404", description = "Note not found on this case")
    public ResponseEntity<Void> deleteNote(@PathVariable Long id, @PathVariable Long noteId) {
        caseService.deleteNote(id, noteId);
        return ResponseEntity.noContent().build();
    }
}
