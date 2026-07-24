package com.replan.ai.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ScenarioDto(

        @JsonProperty("name") String name,
        @JsonProperty("monthly_installment") BigDecimal monthlyInstallment,
        @JsonProperty("loan_duration_months") Integer loanDurationMonths,
        @JsonProperty("loan_end_date") LocalDate loanEndDate,
        @JsonProperty("total_interest") BigDecimal totalInterest,
        @JsonProperty("total_payment") BigDecimal totalPayment,
        @JsonProperty("feasible") Boolean feasible,
        @JsonProperty("notes") String notes) {
}
