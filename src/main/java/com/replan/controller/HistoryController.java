package com.replan.controller;

import com.replan.dto.response.HistoryItemResponse;
import com.replan.dto.response.PagedResponse;
import com.replan.service.HistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/history")
@RequiredArgsConstructor
public class HistoryController {

    private final HistoryService historyService;

    @GetMapping
    public ResponseEntity<PagedResponse<HistoryItemResponse>> listHistory(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String decisionType,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        return ResponseEntity.ok(historyService.listHistory(search, decisionType, page, pageSize));
    }
}
