package com.replan.ai.test;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.replan.ai.dto.request.*;
import com.replan.ai.dto.response.AIResponse;
import com.replan.ai.service.AIService;
import com.replan.loan.enums.LoanStatus;
import com.replan.loan.enums.LoanType;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// Fires a live smoke-test call to the AI service on every boot with
// hardcoded test data — useful for local dev, but must never run against a
// real deployment (see application-prod.properties: SPRING_PROFILES_ACTIVE=prod).
@Component
@RequiredArgsConstructor
@Profile("!prod")
public class AITestRunner implements CommandLineRunner {

    private final AIService aiService;
    private final ObjectMapper objectMapper;

    @Override
    public void run(String... args) throws Exception {

        AIRequest request = buildRequest();

        System.out.println("\n==================================================");
        System.out.println("             SENDING REQUEST TO AI");
        System.out.println("==================================================");

        System.out.println(
                objectMapper.writerWithDefaultPrettyPrinter()
                        .writeValueAsString(request)
        );

        try {

            AIResponse response = aiService.process(request);

            System.out.println("\n==================================================");
            System.out.println("               AI RESPONSE RECEIVED");
            System.out.println("==================================================");

            System.out.println(
                    objectMapper.writerWithDefaultPrettyPrinter()
                            .writeValueAsString(response)
            );

            System.out.println("\n==================== SUCCESS ====================\n");

        } catch (Exception e) {

            System.err.println("\n==================== FAILED =====================");
            System.err.println("Error while calling AI:");
            e.printStackTrace();
            System.err.println("=================================================\n");

        }
    }

    private AIRequest buildRequest() {

        CustomerDto customer = CustomerDto.builder()
                .id(107L)
                .name("Karim Rashed Nizar")
                .nationalId("9871234507")
                .birthDate(LocalDate.parse("1975-12-02"))
                .employer("Elite Business Group")
                .monthlySalary(new BigDecimal("14375.00"))
                .netSalary(new BigDecimal("12500.00"))
                .email("karim.nizar@example.com")
                .phone("0791234507")
                .build();

        LoanDto loan = LoanDto.builder()
                .id(207L)
                .accountNumber("ACC-100507")
                .loanType(LoanType.EDUCATION)
                .originalAmount(new BigDecimal("40000.00"))
                .remainingBalance(new BigDecimal("21000.00"))
                .currentInstallment(new BigDecimal("950.00"))
                .interestRate(new BigDecimal("4.00"))
                .termMonths(60)
                .loanStartDate(LocalDate.parse("2023-06-01"))
                .loanMaturityDate(LocalDate.parse("2028-06-01"))
                .loanStatus(LoanStatus.under_review.name())
                .build();

        RestructuringRequestDto restructuring = RestructuringRequestDto.builder()
                .reason("تأخرت عدة أقساط بسبب ظروف عمل طارئة وأحتاج لإعادة هيكلة القرض بالكامل.")
                .type("DECREASE")
                .build();

        DocumentDto document = DocumentDto.builder()
                .type("SALARY_STATEMENT")
                .file("Salary_Statement/mock_data_test_case_7_manager.pdf")
                .build();

        return AIRequest.builder()
                .id(7L)
                .applicationNumber("APP-2026-0007")
                .status("UNDER_REVIEW")
                .priority(null)
                .createdAt(LocalDateTime.parse("2026-07-05T08:00:00"))
                .updatedAt(LocalDateTime.parse("2026-07-20T09:00:00"))
                .customer(customer)
                .loan(loan)
                .restructuringRequest(restructuring)
                .documents(List.of(document))
                .build();
    }
}