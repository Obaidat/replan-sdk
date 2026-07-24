package com.replan.ai.dto.response;

import com.replan.ai.model.RestructuringScenario;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Builder
@Schema(description = "A restructuring scenario generated for a loan case.")
public class RestructuringScenarioResponse {

    private Long id;
    private String name;
    private BigDecimal monthlyInstallment;
    private Integer loanDurationMonths;
    private LocalDate loanEndDate;
    private BigDecimal totalInterest;
    private BigDecimal totalPayment;
    private Boolean feasible;
    private String notes;

    public static RestructuringScenarioResponse from(RestructuringScenario s) {
        return RestructuringScenarioResponse.builder()
                .id(s.getId())
                .name(s.getName())
                .monthlyInstallment(s.getMonthlyInstallment())
                .loanDurationMonths(s.getLoanDurationMonths())
                .loanEndDate(s.getLoanEndDate())
                .totalInterest(s.getTotalInterest())
                .totalPayment(s.getTotalPayment())
                .feasible(s.getFeasible())
                .notes(s.getNotes())
                .build();
    }
}