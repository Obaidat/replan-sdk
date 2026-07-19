package com.replan.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "ai_assessments")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AiAssessment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "case_id", nullable = false, unique = true)
    private LoanCase loanCase;

    @Column(name = "confidence_score")
    private Integer confidenceScore;

    @Column(name = "executive_summary", columnDefinition = "TEXT")
    private String executiveSummary;

    @Column(name = "reason", columnDefinition = "TEXT")
    private String keyReason;

    @Column(name = "risk", columnDefinition = "TEXT")
    private String potentialRisk;

    @Column(name = "assessed_at")
    private LocalDateTime assessedAt;

    @PrePersist
    public void onCreate() {
        if (assessedAt == null) assessedAt = LocalDateTime.now();
    }
}
