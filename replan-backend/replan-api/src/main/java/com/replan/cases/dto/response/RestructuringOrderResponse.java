package com.replan.cases.dto.response;

import com.replan.loan.Loan;

import com.replan.cases.RestructuringOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
@Schema(description = "The customer's restructuring request. requestedInstallment is the editable field shown in Loan Information.")
public class RestructuringOrderResponse {
    private BigDecimal requestedInstallment;
    private Integer currentTermMonths;
    private Integer requestedTermMonths;

    @Schema(description = "Free-text restructure label today (e.g. \"Term extension\"); candidate for a formal enum if the set turns out to be fixed.")
    private String restructureType;

    private String hardshipType;
    private String reasonText;

    public static RestructuringOrderResponse from(RestructuringOrder r) {
        if (r == null) return null;
        return RestructuringOrderResponse.builder()
                .requestedInstallment(r.getRequestedInstallment())
                .currentTermMonths(r.getCurrentTermMonths())
                .requestedTermMonths(r.getRequestedTermMonths())
                .restructureType(r.getRestructureType())
                .hardshipType(r.getHardshipType() != null ? r.getHardshipType().name() : null)
                .reasonText(r.getReasonText())
                .build();
    }
}
