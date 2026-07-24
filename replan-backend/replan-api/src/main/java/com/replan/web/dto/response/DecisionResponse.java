package com.replan.web.dto.response;

import com.replan.web.model.Decision;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
@Schema(description = "The committee decision recorded for a case, echoing back the installment and selected scenario that were saved.")
public class DecisionResponse {
    private Long id;
    private String decisionType;
    private String notes;

    @Schema(description = "Derived server-side from the authenticated committee member's session.")
    private String committeeName;

    private String decidedByName;
    private Long decidedById;

    @Schema(description = "Echoes back the installment value persisted to the case's restructuring order.")
    private BigDecimal requestedInstallment;

    @Schema(description = "Echoes back which restructuring scenario, if any, the decision applied to.")
    private Long selectedScenarioId;

    private LocalDateTime decidedAt;

    public static DecisionResponse from(Decision d) {
        if (d == null) return null;
        var order = d.getLoanCase() != null ? d.getLoanCase().getRestructuringOrder() : null;
        return DecisionResponse.builder()
                .id(d.getId())
                .decisionType(d.getDecisionType().name())
                .notes(d.getNotes())
                .committeeName(d.getCommitteeName())
                .decidedByName(d.getDecidedBy() != null ? d.getDecidedBy().getFullName() : null)
                .decidedById(d.getDecidedBy() != null ? d.getDecidedBy().getId() : null)
                .requestedInstallment(order != null ? order.getRequestedInstallment() : null)
                .selectedScenarioId(d.getSelectedScenario() != null ? d.getSelectedScenario().getId() : null)
                .decidedAt(d.getDecidedAt())
                .build();
    }
}
