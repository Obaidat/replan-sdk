package com.replan.ai.service;

import com.replan.ai.client.AIClient;
import com.replan.ai.dto.request.AIRequest;
import com.replan.ai.dto.response.AIResponse;
import com.replan.ai.dto.response.ScenarioDto;
import com.replan.ai.exception.AIException;
import com.replan.ai.model.RestructuringScenario;
import com.replan.ai.repository.RestructuringScenarioRepository;
import com.replan.web.model.LoanCase;
import com.replan.web.repository.LoanCaseRepository; // adjust package to wherever this lives
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AIService {

    private final AIClient aiClient;
    private final RestructuringScenarioRepository restructuringScenarioRepository;
    private final LoanCaseRepository loanCaseRepository;

    public AIResponse process(AIRequest request) {
        AIResponse aiResponse = aiClient.processCase(request);

        List<RestructuringScenario> scenarios = toEntities(aiResponse);

        if (!scenarios.isEmpty()) {
            restructuringScenarioRepository.saveAll(scenarios);
        }

        return aiResponse;
    }

    private List<RestructuringScenario> toEntities(AIResponse response) {
        if (response.stage2() == null || response.stage2().scenarios().isEmpty()) {
            return List.of();
        }

        Long caseId = response.caseId();
        if (caseId == null) {
            throw new AIException(
                    "AI response did not include a case_id; cannot link restructuring scenarios");
        }

        LoanCase loanCase = loanCaseRepository.findById(caseId)
                .orElseThrow(() -> new AIException("No LoanCase found for case_id " + caseId));

        return response.stage2().scenarios().stream()
                .map(dto -> toEntity(dto, loanCase))
                .toList();
    }

    private RestructuringScenario toEntity(ScenarioDto dto, LoanCase loanCase) {
        return RestructuringScenario.builder()
                .loanCase(loanCase)
                .name(dto.name())
                .monthlyInstallment(dto.monthlyInstallment())
                .loanDurationMonths(dto.loanDurationMonths())
                .loanEndDate(dto.loanEndDate())
                .totalInterest(dto.totalInterest())
                .totalPayment(dto.totalPayment())
                .feasible(dto.feasible())
                .notes(dto.notes())
                .build();
    }
}