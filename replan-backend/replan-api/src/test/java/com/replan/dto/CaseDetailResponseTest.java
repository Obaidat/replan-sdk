package com.replan.dto;

import com.replan.cases.dto.response.CaseDetailResponse;
import com.replan.cases.dto.response.CaseListItemResponse;
import com.replan.cases.dto.response.DecisionResponse;
import com.replan.cases.dto.response.DocumentResponse;
import com.replan.cases.dto.response.RestructuringOrderResponse;
import com.replan.ai.dto.response.RestructuringScenarioResponse;
import com.replan.cases.*;
import com.replan.customer.*;
import com.replan.loan.*;
import com.replan.employee.*;
import com.replan.cases.enums.*;
import com.replan.customer.enums.*;
import com.replan.loan.enums.*;
import com.replan.employee.enums.*;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CaseDetailResponseTest {

    @Test
    void from_populatesCustomerNetSalary() {
        Customer customer = Customer.builder()
                .id(1L).fullName("Jane Doe").nationalId("N1")
                .birthDate(LocalDate.of(1990, 1, 1)).employer("Acme")
                .monthlySalary(new BigDecimal("1000.00"))
                .netSalary(new BigDecimal("820.00"))
                .email("jane@example.com").phone("555-0100")
                .build();

        Loan loan = Loan.builder()
                .id(1L).accountNumber("ACC-1").loanType(LoanType.PERSONAL)
                .originalAmount(new BigDecimal("5000")).remainingBalance(new BigDecimal("4000"))
                .currentInstallment(new BigDecimal("100")).interestRate(new BigDecimal("5.0"))
                .termMonths(36).status(LoanStatus.ACTIVE).build();

        LoanCase loanCase = LoanCase.builder()
                .id(1L).applicationNumber("APP-0001").customer(customer).loan(loan)
                .status(CaseStatus.UNDER_REVIEW).priority(CasePriority.LOW).build();

        RestructuringOrder order = RestructuringOrder.builder()
                .loanCase(loanCase).requestedInstallment(new BigDecimal("90"))
                .currentTermMonths(36).requestedTermMonths(48)
                .restructureType("Term extension").hardshipType(HardshipType.OTHER)
                .reasonText("test").build();
        loanCase.setRestructuringOrder(order);

        Document doc = Document.builder().id(1L).name("Salary Statement")
                .status(DocumentStatus.PENDING).storageKey("key-1").build();
        loanCase.setDocuments(List.of(doc));
        loanCase.setRestructuringScenarios(List.of());
        loanCase.setNotes(List.of());

        CaseDetailResponse response = CaseDetailResponse.from(loanCase, key -> "https://files.example.com/" + key);

        assertThat(response.getCustomerMonthlySalary()).isEqualByComparingTo("1000.00");
        assertThat(response.getCustomerNetSalary()).isEqualByComparingTo("820.00");
        assertThat(response.getDocuments()).hasSize(1);
        assertThat(response.getDocuments().get(0).getFileUrl()).isEqualTo("https://files.example.com/key-1");
    }

    @Test
    void dtos_neverExposeObsoleteAiAssessmentOrCreditReportFields() {
        List<Class<?>> responseDtos = List.of(
                CaseDetailResponse.class,
                CaseListItemResponse.class,
                DocumentResponse.class,
                RestructuringOrderResponse.class,
                RestructuringScenarioResponse.class,
                DecisionResponse.class
        );

        for (Class<?> dto : responseDtos) {
            for (Field field : dto.getDeclaredFields()) {
                String name = field.getName().toLowerCase();
                assertThat(name)
                        .as("field on %s", dto.getSimpleName())
                        .doesNotContain("aiassessment")
                        .doesNotContain("creditreport");
            }
        }
    }
}
