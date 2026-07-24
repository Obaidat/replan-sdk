package com.replan.web.dto.response;

import com.replan.web.model.LoanCase;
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
    private String restructuringType;
    private BigDecimal remainingBalance;
    private BigDecimal requestedInstallment;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static CaseListItemResponse from(LoanCase c) {
        var ro = c.getRestructuringOrder();
        return CaseListItemResponse.builder()
                .id(c.getId())
                .applicationNumber(c.getApplicationNumber())
                .customerName(c.getCustomer().getFullName())
                .accountNumber(c.getLoan().getAccountNumber())
                .status(c.getStatus().name())
                .priority(c.getPriority().name())
                .loanType(c.getLoan().getLoanType().name())
                .restructuringType(c.getRestructuringType() != null ? c.getRestructuringType().name() : null)
                .remainingBalance(c.getLoan().getRemainingBalance())
                .requestedInstallment(ro != null ? ro.getRequestedInstallment() : null)
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .build();
    }
}
