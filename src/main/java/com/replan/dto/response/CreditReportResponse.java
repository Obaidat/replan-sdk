package com.replan.dto.response;

import com.replan.model.CreditReport;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class CreditReportResponse {
    private Long id;
    private Integer creditScore;
    private BigDecimal debtToIncomeRatio;
    private Integer latePaymentsCount;
    private Integer existingLoansCount;
    private LocalDateTime reportedAt;

    public static CreditReportResponse from(CreditReport r) {
        if (r == null) return null;
        return CreditReportResponse.builder()
                .id(r.getId())
                .creditScore(r.getCreditScore())
                .debtToIncomeRatio(r.getDebtToIncomeRatio())
                .latePaymentsCount(r.getLatePaymentsCount())
                .existingLoansCount(r.getExistingLoansCount())
                .reportedAt(r.getReportedAt())
                .build();
    }
}
