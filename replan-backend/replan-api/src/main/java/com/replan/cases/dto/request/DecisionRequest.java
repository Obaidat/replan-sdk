package com.replan.cases.dto.request;

import com.replan.cases.dto.response.DecisionResponse;
import com.replan.cases.service.CaseService;
import com.replan.loan.Loan;

import com.replan.cases.enums.DecisionType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Schema(description = "Committee decision submitted for a case.")
public class DecisionRequest {
    @NotNull
    private DecisionType decisionType;

    private String notes;

    @NotNull
    @Schema(description = "The (possibly committee-edited) installment value from Loan Information. Required — persisted against the case's restructuring order.", example = "250.00")
    private BigDecimal requestedInstallment;

    @Schema(description = "Which of the case's restructuring scenarios the committee member had selected. Nullable — persisted and echoed back so downstream consumers know which option the decision applied to.", example = "2")
    private Long selectedScenarioId;

    // committeeName is intentionally not accepted here: it is derived
    // server-side from the authenticated session (see DecisionResponse /
    // CaseService#submitDecision) rather than trusted as client-supplied text.
}
