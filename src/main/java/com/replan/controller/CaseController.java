package com.replan.controller;

import com.replan.dto.request.DecisionRequest;
import com.replan.dto.request.NoteRequest;
import com.replan.dto.request.UpdateCaseRequest;
import com.replan.dto.response.*;
import com.replan.service.CaseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cases")
@RequiredArgsConstructor
public class CaseController {

    private final CaseService caseService;

    @GetMapping("/stats")
    public ResponseEntity<CaseStatsResponse> getStats() {
        return ResponseEntity.ok(caseService.getStats());
    }

    @GetMapping
    public ResponseEntity<PagedResponse<CaseListItemResponse>> listCases(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        return ResponseEntity.ok(caseService.listCases(search, priority, status, page, pageSize));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CaseDetailResponse> getCaseDetail(@PathVariable Long id) {
        return ResponseEntity.ok(caseService.getCaseDetail(id));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<CaseDetailResponse> updateCase(
            @PathVariable Long id,
            @RequestBody UpdateCaseRequest request) {
        return ResponseEntity.ok(caseService.updateCase(id, request));
    }

    @PostMapping("/{id}/decision")
    public ResponseEntity<DecisionResponse> submitDecision(
            @PathVariable Long id,
            @Valid @RequestBody DecisionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(caseService.submitDecision(id, request, userDetails.getUsername()));
    }

    @PostMapping("/{id}/notes")
    public ResponseEntity<NoteResponse> addNote(
            @PathVariable Long id,
            @Valid @RequestBody NoteRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(caseService.addNote(id, request, userDetails.getUsername()));
    }
}
