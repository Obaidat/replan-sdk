package com.replan.ai.service;

import com.replan.ai.client.AIClient;
import com.replan.ai.dto.request.AIRequest;
import com.replan.ai.dto.response.AIResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AIService {

    private final AIClient aiClient;

    public AIResponse process(AIRequest request) {
        return aiClient.processCase(request);
    }
}