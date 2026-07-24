package com.replan.service;

import com.replan.ai.model.RestructuringScenario;
import com.replan.ai.repository.RestructuringScenarioRepository;
import com.replan.cases.dto.request.DecisionRequest;
import com.replan.cases.dto.response.DecisionResponse;
import com.replan.common.ResourceNotFoundException;
import com.replan.cases.*;
import com.replan.customer.*;
import com.replan.loan.*;
import com.replan.employee.*;
import com.replan.cases.enums.*;
import com.replan.customer.enums.*;
import com.replan.loan.enums.*;
import com.replan.employee.enums.*;
import com.replan.cases.repository.*;
import com.replan.customer.repository.*;
import com.replan.loan.repository.*;
import com.replan.employee.repository.*;
import com.replan.cases.service.CaseService;
import com.replan.cases.service.DocumentUrlService;
import com.replan.loan.service.LoanEligibilityService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CaseServiceTest {

    @Mock private LoanCaseRepository caseRepository;
    @Mock private CaseNoteRepository noteRepository;
    @Mock private DecisionRepository decisionRepository;
    @Mock private EmployeeRepository employeeRepository;
    @Mock private RestructuringScenarioRepository scenarioRepository;
    @Mock private DocumentUrlService documentUrlService;
    @Mock private LoanEligibilityService loanEligibilityService;

    @InjectMocks
    private CaseService caseService;

    private LoanCase loanCase;
    private Employee officer;
    private RestructuringOrder order;
    private RestructuringScenario scenario1;
    private RestructuringScenario scenario2;

    @BeforeEach
    void setUp() {
        Customer customer = Customer.builder().id(1L).fullName("Test Customer").build();
        Loan loan = Loan.builder().id(1L).accountNumber("LN-TEST-001").loanType(LoanType.PERSONAL).build();

        officer = Employee.builder().id(1L).fullName("Sara Masri").email("sara@bankjo.com")
                .role(Role.OFFICER).build();

        loanCase = LoanCase.builder().id(10L).applicationNumber("APP-TEST-0001")
                .customer(customer).loan(loan).status(CaseStatus.UNDER_REVIEW)
                .priority(CasePriority.MEDIUM).build();

        order = RestructuringOrder.builder().id(1L).loanCase(loanCase)
                .requestedInstallment(new BigDecimal("300.00"))
                .currentTermMonths(60).requestedTermMonths(72)
                .restructureType("Term extension").hardshipType(HardshipType.JOB_LOSS)
                .reasonText("test").build();
        loanCase.setRestructuringOrder(order);

        scenario1 = RestructuringScenario.builder().id(101L).loanCase(loanCase).name("Extended Term")
                .monthlyInstallment(new BigDecimal("200.00")).loanDurationMonths(96)
                .totalPayment(new BigDecimal("19200.00")).feasible(false).build();
        scenario2 = RestructuringScenario.builder().id(102L).loanCase(loanCase).name("Balanced")
                .monthlyInstallment(new BigDecimal("300.00")).loanDurationMonths(72)
                .totalPayment(new BigDecimal("21600.00")).feasible(true).build();
        loanCase.setRestructuringScenarios(List.of(scenario1, scenario2));
    }

    @Test
    void submitDecision_persistsAndEchoesRequestedInstallmentAndSelectedScenario() {
        DecisionRequest request = new DecisionRequest();
        request.setDecisionType(DecisionType.APPROVED);
        request.setNotes("Looks good");
        request.setRequestedInstallment(new BigDecimal("275.00"));
        request.setSelectedScenarioId(102L);

        when(caseRepository.findById(10L)).thenReturn(Optional.of(loanCase));
        when(employeeRepository.findByEmail("sara@bankjo.com")).thenReturn(Optional.of(officer));
        when(scenarioRepository.findById(102L)).thenReturn(Optional.of(scenario2));
        when(decisionRepository.save(any(Decision.class))).thenAnswer(inv -> inv.getArgument(0));

        DecisionResponse response = caseService.submitDecision(10L, request, "sara@bankjo.com");

        // The (possibly committee-edited) installment is persisted to the restructuring order.
        assertThat(order.getRequestedInstallment()).isEqualByComparingTo("275.00");
        assertThat(loanCase.getStatus()).isEqualTo(CaseStatus.APPROVED);

        // The response echoes both values back.
        assertThat(response.getRequestedInstallment()).isEqualByComparingTo("275.00");
        assertThat(response.getSelectedScenarioId()).isEqualTo(102L);
        assertThat(response.getDecisionType()).isEqualTo("APPROVED");

        verify(decisionRepository).save(any(Decision.class));
        verify(caseRepository).save(loanCase);
    }

    @Test
    void submitDecision_allowsNullSelectedScenarioId() {
        DecisionRequest request = new DecisionRequest();
        request.setDecisionType(DecisionType.NEED_MORE_INFORMATION);
        request.setRequestedInstallment(new BigDecimal("300.00"));
        request.setSelectedScenarioId(null);

        when(caseRepository.findById(10L)).thenReturn(Optional.of(loanCase));
        when(employeeRepository.findByEmail("sara@bankjo.com")).thenReturn(Optional.of(officer));
        when(decisionRepository.save(any(Decision.class))).thenAnswer(inv -> inv.getArgument(0));

        DecisionResponse response = caseService.submitDecision(10L, request, "sara@bankjo.com");

        assertThat(response.getSelectedScenarioId()).isNull();
        verify(scenarioRepository, never()).findById(any());
    }

    @Test
    void submitDecision_rejectsScenarioIdBelongingToAnotherCase() {
        DecisionRequest request = new DecisionRequest();
        request.setDecisionType(DecisionType.APPROVED);
        request.setRequestedInstallment(new BigDecimal("300.00"));
        request.setSelectedScenarioId(999L);

        LoanCase otherCase = LoanCase.builder().id(99L).build();
        RestructuringScenario foreignScenario = RestructuringScenario.builder()
                .id(999L).loanCase(otherCase).build();

        when(caseRepository.findById(10L)).thenReturn(Optional.of(loanCase));
        when(employeeRepository.findByEmail("sara@bankjo.com")).thenReturn(Optional.of(officer));
        when(scenarioRepository.findById(999L)).thenReturn(Optional.of(foreignScenario));

        assertThatThrownBy(() -> caseService.submitDecision(10L, request, "sara@bankjo.com"))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(decisionRepository, never()).save(any());
    }

    @Test
    void submitDecision_rejectsUnknownScenarioId() {
        DecisionRequest request = new DecisionRequest();
        request.setDecisionType(DecisionType.APPROVED);
        request.setRequestedInstallment(new BigDecimal("300.00"));
        request.setSelectedScenarioId(555L);

        when(caseRepository.findById(10L)).thenReturn(Optional.of(loanCase));
        when(employeeRepository.findByEmail("sara@bankjo.com")).thenReturn(Optional.of(officer));
        when(scenarioRepository.findById(555L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> caseService.submitDecision(10L, request, "sara@bankjo.com"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getCaseDetail_throwsWhenCaseNotFound() {
        when(caseRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> caseService.getCaseDetail(404L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getCaseDetail_throwsWhenCaseNotActive() {
        loanCase.setStatus(CaseStatus.APPROVED);
        when(caseRepository.findById(10L)).thenReturn(Optional.of(loanCase));

        assertThatThrownBy(() -> caseService.getCaseDetail(10L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
