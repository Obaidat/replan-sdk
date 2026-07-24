package com.replan.mobile.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Builder
public class ApprovedTermsResponse {
    private BigDecimal monthlyPayment;
    private BigDecimal interestRate;
    private Integer remainingTermMonths;
    private LocalDate effectiveDate;
    private String currency;
}
