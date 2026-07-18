package com.replan.dto.response;

import com.replan.model.Decision;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class DecisionResponse {
    private Long id;
    private String decisionType;
    private String notes;
    private String committeeName;
    private String decidedByName;
    private Long decidedById;
    private LocalDateTime decidedAt;

    public static DecisionResponse from(Decision d) {
        if (d == null) return null;
        return DecisionResponse.builder()
                .id(d.getId())
                .decisionType(d.getDecisionType().name())
                .notes(d.getNotes())
                .committeeName(d.getCommitteeName())
                .decidedByName(d.getDecidedBy() != null ? d.getDecidedBy().getFullName() : null)
                .decidedById(d.getDecidedBy() != null ? d.getDecidedBy().getId() : null)
                .decidedAt(d.getDecidedAt())
                .build();
    }
}
