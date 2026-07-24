package com.replan.ai.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.replan.loan.enums.LoanStatus;
import com.replan.loan.enums.LoanType;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Builder
public record LoanDto(

        Long id,
        String accountNumber,
        LoanType loanType,
        @JsonFormat(shape = JsonFormat.Shape.STRING)
        BigDecimal originalAmount,
        @JsonFormat(shape = JsonFormat.Shape.STRING)
        BigDecimal remainingBalance,
        @JsonFormat(shape = JsonFormat.Shape.STRING)
        BigDecimal currentInstallment,
        @JsonFormat(shape = JsonFormat.Shape.STRING)
        BigDecimal interestRate,
        Integer termMonths,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
        LocalDate loanStartDate,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
        LocalDate loanMaturityDate,
        LoanStatus loanStatus) {
}
