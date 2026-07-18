package com.replan.dto.response;

import com.replan.model.AiAssessment;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class AiAssessmentResponse {
    private Long id;
    private String eligibility;
    private Integer confidenceScore;
    private String keyReason;
    private String potentialRisk;
    private LocalDateTime assessedAt;

    public static AiAssessmentResponse from(AiAssessment a) {
        if (a == null) return null;
        return AiAssessmentResponse.builder()
                .id(a.getId())
                .eligibility(a.getEligibility().name())
                .confidenceScore(a.getConfidenceScore())
                .keyReason(a.getKeyReason())
                .potentialRisk(a.getPotentialRisk())
                .assessedAt(a.getAssessedAt())
                .build();
    }
}
