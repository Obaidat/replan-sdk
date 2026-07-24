package com.replan.history.dto.response;

import com.replan.cases.LoanCase;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class HistoryItemResponse {
    private Long id;
    private String applicationNumber;
    private String customerName;
    private String accountNumber;
    private String loanType;
    private BigDecimal remainingBalance;
    private String decisionType;
    private String decidedByName;
    private String committeeName;
    private String decisionNotes;
    private LocalDateTime decidedAt;
    private LocalDateTime createdAt;

    public static HistoryItemResponse from(LoanCase c) {
        var d = c.getDecision();
        return HistoryItemResponse.builder()
                .id(c.getId())
                .applicationNumber(c.getApplicationNumber())
                .customerName(c.getCustomer().getFullName())
                .accountNumber(c.getLoan().getAccountNumber())
                .loanType(c.getLoan().getLoanType().name())
                .remainingBalance(c.getLoan().getRemainingBalance())
                .decisionType(d != null ? d.getDecisionType().name() : null)
                .decidedByName(d != null && d.getDecidedBy() != null ? d.getDecidedBy().getFullName() : null)
                .committeeName(d != null ? d.getCommitteeName() : null)
                .decisionNotes(d != null ? d.getNotes() : null)
                .decidedAt(d != null ? d.getDecidedAt() : null)
                .createdAt(c.getCreatedAt())
                .build();
    }
}
