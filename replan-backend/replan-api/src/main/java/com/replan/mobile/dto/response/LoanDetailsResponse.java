package com.replan.mobile.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Builder
@Schema(description = "Backs the mobile Loan Details screen.")
public class LoanDetailsResponse {
    private String id;
    private String name;

    @Schema(description = "eligible_for_restructuring | under_review | not_eligible (extension)")
    private String status;

    private BigDecimal remainingBalance;
    private BigDecimal originalLoanAmount;
    private BigDecimal interestRate;
    private BigDecimal monthlyPayment;
    private Integer remainingTermMonths;
    private LocalDate nextPaymentDate;
    private LocalDate loanStartDate;
    private String currency;
}
