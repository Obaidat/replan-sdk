package com.replan.cases.dto.response;

import com.replan.cases.dto.response.DecisionResponse;
import com.replan.cases.dto.response.DocumentResponse;
import com.replan.cases.dto.response.NoteResponse;
import com.replan.cases.dto.response.RestructuringOrderResponse;
import com.replan.customer.Customer;
import com.replan.loan.Loan;

import com.replan.ai.dto.response.RestructuringScenarioResponse;
import com.replan.cases.LoanCase;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Function;

@Getter
@Builder
@Schema(description = "Full case detail for the committee review workflow. aiAssessment and creditReport have been removed; see restructuringOrder, documents (exactly 3), and restructuringScenarios (exactly 3, one recommended).")
public class CaseDetailResponse {
    // Case core
    private Long id;
    private String applicationNumber;
    private String status;
    private String priority;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Customer
    private Long customerId;
    private String customerName;
    private String customerNationalId;
    private LocalDate customerBirthDate;
    private String customerEmployer;
    private BigDecimal customerMonthlySalary;
    private BigDecimal customerNetSalary;
    private String customerEmail;
    private String customerPhone;

    // Loan
    private Long loanId;
    private String accountNumber;
    private String loanType;
    private BigDecimal originalAmount;
    private BigDecimal remainingBalance;
    private BigDecimal currentInstallment;
    private BigDecimal interestRate;
    private Integer termMonths;
    private LocalDate loanStartDate;
    private LocalDate loanMaturityDate;
    private String loanStatus;

    // Assigned officer
    private Long assignedOfficerId;
    private String assignedOfficerName;

    // Related data
    private RestructuringOrderResponse restructuringOrder;
    private List<DocumentResponse> documents;
    private List<RestructuringScenarioResponse> restructuringScenarios;
    private List<NoteResponse> notes;
    private DecisionResponse decision;

    public static CaseDetailResponse from(LoanCase c, Function<String, String> fileUrlResolver) {
        var customer = c.getCustomer();
        var loan = c.getLoan();
        var officer = c.getAssignedOfficer();
        return CaseDetailResponse.builder()
                .id(c.getId())
                .applicationNumber(c.getApplicationNumber())
                .status(c.getStatus().name())
                .priority(c.getPriority().name())
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                // Customer
                .customerId(customer.getId())
                .customerName(customer.getFullName())
                .customerNationalId(customer.getNationalId())
                .customerBirthDate(customer.getBirthDate())
                .customerEmployer(customer.getEmployer())
                .customerMonthlySalary(customer.getMonthlySalary())
                .customerNetSalary(customer.getNetSalary())
                .customerEmail(customer.getEmail())
                .customerPhone(customer.getPhone())
                // Loan
                .loanId(loan.getId())
                .accountNumber(loan.getAccountNumber())
                .loanType(loan.getLoanType().name())
                .originalAmount(loan.getOriginalAmount())
                .remainingBalance(loan.getRemainingBalance())
                .currentInstallment(loan.getCurrentInstallment())
                .interestRate(loan.getInterestRate())
                .termMonths(loan.getTermMonths())
                .loanStartDate(loan.getStartDate())
                .loanMaturityDate(loan.getMaturityDate())
                .loanStatus(loan.getStatus().name())
                // Officer
                .assignedOfficerId(officer != null ? officer.getId() : null)
                .assignedOfficerName(officer != null ? officer.getFullName() : null)
                // Nested
                .restructuringOrder(RestructuringOrderResponse.from(c.getRestructuringOrder()))
                .documents(c.getDocuments().stream()
                        .map(d -> DocumentResponse.from(d, fileUrlResolver.apply(d.getStorageKey())))
                        .toList())
                .restructuringScenarios(c.getRestructuringScenarios().stream()
                        .map(RestructuringScenarioResponse::from).toList())
                .notes(c.getNotes().stream().map(NoteResponse::from).toList())
                .decision(DecisionResponse.from(c.getDecision()))
                .build();
    }
}
