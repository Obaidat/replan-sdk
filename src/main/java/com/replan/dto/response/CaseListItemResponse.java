package com.replan.dto.response;

import com.replan.model.LoanCase;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class CaseListItemResponse {
    private Long id;
    private String applicationNumber;
    private String customerName;
    private String accountNumber;
    private String status;
    private String priority;
    private String loanType;
    private BigDecimal remainingBalance;
    private BigDecimal requestedInstallment;
    private Integer aiConfidence;
    private String aiEligibility;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static CaseListItemResponse from(LoanCase c) {
        var ai = c.getAiAssessment();
        var ro = c.getRestructuringOrder();
        return CaseListItemResponse.builder()
                .id(c.getId())
                .applicationNumber(c.getApplicationNumber())
                .customerName(c.getCustomer().getFullName())
                .accountNumber(c.getLoan().getAccountNumber())
                .status(c.getStatus().name())
                .priority(c.getPriority().name())
                .loanType(c.getLoan().getLoanType().name())
                .remainingBalance(c.getLoan().getRemainingBalance())
                .requestedInstallment(ro != null ? ro.getRequestedInstallment() : null)
                .aiConfidence(ai != null ? ai.getConfidenceScore() : null)
                .aiEligibility(ai != null ? ai.getEligibility().name() : null)
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .build();
    }
}
