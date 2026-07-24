package com.replan.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.replan.web.dto.request.DecisionRequest;
import com.replan.web.model.enums.DecisionType;
import com.replan.web.repository.LoanCaseRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Exercises the real application context (seeded via DataLoader against an
 * in-memory H2 database — see application-test.properties) through MockMvc,
 * to verify the actual JSON contract described in the integration report.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CaseControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private LoanCaseRepository loanCaseRepository;

    @Test
    @WithMockUser(username = "sara.masri@bankjo.com", roles = "OFFICER")
    void listCases_returnsRequiredFieldsAndPagination() throws Exception {
        mockMvc.perform(get("/cases").param("page", "1").param("pageSize", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isArray())
                .andExpect(jsonPath("$.items[0].id").exists())
                .andExpect(jsonPath("$.items[0].applicationNumber").exists())
                .andExpect(jsonPath("$.items[0].customerName").exists())
                .andExpect(jsonPath("$.items[0].accountNumber").exists())
                .andExpect(jsonPath("$.items[0].status").exists())
                .andExpect(jsonPath("$.items[0].priority").exists())
                .andExpect(jsonPath("$.items[0].loanType").exists())
                .andExpect(jsonPath("$.items[0].restructuringType").exists())
                .andExpect(jsonPath("$.items[0].remainingBalance").exists())
                .andExpect(jsonPath("$.items[0].requestedInstallment").exists())
                .andExpect(jsonPath("$.items[0].createdAt").exists())
                .andExpect(jsonPath("$.items[0].updatedAt").exists())
                .andExpect(jsonPath("$.items[0].aiAssessment").doesNotExist())
                .andExpect(jsonPath("$.items[0].creditReport").doesNotExist());
    }

    @Test
    @WithMockUser(username = "sara.masri@bankjo.com", roles = "OFFICER")
    void getCaseDetail_returnsFullShapeWithThreeDocumentsAndThreeScenarios() throws Exception {
        Long caseId = loanCaseRepository.findAll().stream()
                .filter(c -> "APP-2024-0001".equals(c.getApplicationNumber()))
                .findFirst().orElseThrow().getId();

        mockMvc.perform(get("/cases/{id}", caseId))
                .andExpect(status().isOk())
                // Customer block, including net salary (previously unset — see fix)
                .andExpect(jsonPath("$.customerName").exists())
                .andExpect(jsonPath("$.customerNationalId").exists())
                .andExpect(jsonPath("$.customerMonthlySalary").exists())
                .andExpect(jsonPath("$.customerNetSalary").exists())
                // Loan block
                .andExpect(jsonPath("$.accountNumber").exists())
                .andExpect(jsonPath("$.loanType").exists())
                .andExpect(jsonPath("$.remainingBalance").exists())
                // Restructuring order
                .andExpect(jsonPath("$.restructuringOrder.requestedInstallment").exists())
                .andExpect(jsonPath("$.restructuringOrder.hardshipType").exists())
                // Exactly 3 documents with the required names
                .andExpect(jsonPath("$.documents.length()").value(3))
                .andExpect(jsonPath("$.documents[*].fileUrl").exists())
                .andExpect(jsonPath("$.documents[?(@.name=='Salary Statement')]").exists())
                .andExpect(jsonPath("$.documents[?(@.name=='Supporting Document')]").exists())
                .andExpect(jsonPath("$.documents[?(@.name=='CRIF Document')]").exists())
                // Exactly 3 scenarios, exactly one recommended
                .andExpect(jsonPath("$.restructuringScenarios.length()").value(3))
                .andExpect(jsonPath("$.restructuringScenarios[?(@.recommended==true)].length()").value(1))
                // Obsolete fields must never appear
                .andExpect(jsonPath("$.aiAssessment").doesNotExist())
                .andExpect(jsonPath("$.creditReport").doesNotExist());
    }

    @Test
    @WithMockUser(username = "sara.masri@bankjo.com", roles = "OFFICER")
    void getCaseDetail_returns404ForUnknownCase() throws Exception {
        mockMvc.perform(get("/cases/{id}", 999_999))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "sara.masri@bankjo.com", roles = "OFFICER")
    void submitDecision_requiresRequestedInstallment() throws Exception {
        Long caseId = loanCaseRepository.findAll().stream()
                .filter(c -> "APP-2024-0002".equals(c.getApplicationNumber()))
                .findFirst().orElseThrow().getId();

        DecisionRequest request = new DecisionRequest();
        request.setDecisionType(DecisionType.APPROVED);
        // requestedInstallment intentionally omitted

        mockMvc.perform(post("/cases/{id}/decision", caseId)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "sara.masri@bankjo.com", roles = "OFFICER")
    void submitDecision_persistsAndEchoesInstallmentAndScenario() throws Exception {
        var loanCase = loanCaseRepository.findAll().stream()
                .filter(c -> "APP-2024-0006".equals(c.getApplicationNumber()))
                .findFirst().orElseThrow();
        Long scenarioId = loanCase.getRestructuringScenarios().get(1).getId();

        DecisionRequest request = new DecisionRequest();
        request.setDecisionType(DecisionType.APPROVED);
        request.setNotes("Approved after review");
        request.setRequestedInstallment(new BigDecimal("265.50"));
        request.setSelectedScenarioId(scenarioId);

        mockMvc.perform(post("/cases/{id}/decision", loanCase.getId())
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requestedInstallment").value(265.50))
                .andExpect(jsonPath("$.selectedScenarioId").value(scenarioId));
    }

    @Test
    @WithMockUser(username = "sara.masri@bankjo.com", roles = "OFFICER")
    void submitDecision_rejectsScenarioFromAnotherCase() throws Exception {
        var case1 = loanCaseRepository.findAll().stream()
                .filter(c -> "APP-2024-0001".equals(c.getApplicationNumber()))
                .findFirst().orElseThrow();
        var case2 = loanCaseRepository.findAll().stream()
                .filter(c -> "APP-2024-0002".equals(c.getApplicationNumber()))
                .findFirst().orElseThrow();
        Long foreignScenarioId = case2.getRestructuringScenarios().get(0).getId();

        DecisionRequest request = new DecisionRequest();
        request.setDecisionType(DecisionType.APPROVED);
        request.setRequestedInstallment(new BigDecimal("300.00"));
        request.setSelectedScenarioId(foreignScenarioId);

        mockMvc.perform(post("/cases/{id}/decision", case1.getId())
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void endpoints_requireAuthentication() throws Exception {
        // Unauthenticated requests are rejected (401 or 403 depending on the
        // configured entry point) — either way, access must not be granted.
        mockMvc.perform(get("/cases"))
                .andExpect(status().is4xxClientError());
    }
}
