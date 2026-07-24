package com.replan.ai.controller;

import com.replan.ai.dto.request.AIRequest;
import com.replan.ai.dto.response.AIResponse;
import com.replan.ai.service.AIService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AIController {

    private final AIService aiService;

    @PostMapping("/process")
    public ResponseEntity<AIResponse> processCase(@Valid @RequestBody AIRequest request) {
        return ResponseEntity.ok(aiService.process(request));
    }
}