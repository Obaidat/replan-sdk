package com.replan.history.controller;

import com.replan.history.dto.response.HistoryItemResponse;
import com.replan.common.PagedResponse;
import com.replan.history.service.HistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/history")
@RequiredArgsConstructor
@Tag(name = "History", description = "Decided (approved/rejected) case history")
public class HistoryController {

    private final HistoryService historyService;

    @GetMapping
    @Operation(summary = "List decided cases")
    public ResponseEntity<PagedResponse<HistoryItemResponse>> listHistory(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String decisionType,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        return ResponseEntity.ok(historyService.listHistory(search, decisionType, page, pageSize));
    }
}
