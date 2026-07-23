package com.replan.dto.response;

import com.replan.model.RestructuringScenario;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
@Schema(description = "One of the case's 3 restructuring scenarios. Exactly one scenario per case has recommended=true.")
public class RestructuringScenarioResponse {
    private Long id;
    private String name;
    private BigDecimal monthlyInstallment;
    private Integer termMonths;
    private BigDecimal totalRepayment;
    private String description;
    private boolean recommended;

    public static RestructuringScenarioResponse from(RestructuringScenario s) {
        return RestructuringScenarioResponse.builder()
                .id(s.getId())
                .name(s.getName())
                .monthlyInstallment(s.getMonthlyInstallment())
                .termMonths(s.getTermMonths())
                .totalRepayment(s.getTotalRepayment())
                .description(s.getDescription())
                .recommended(s.isRecommended())
                .build();
    }
}
