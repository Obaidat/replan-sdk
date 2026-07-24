package com.replan.cases;

import com.replan.cases.LoanCase;
import com.replan.employee.Employee;

import com.replan.ai.model.RestructuringScenario;
import com.replan.cases.enums.DecisionType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "decisions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Decision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "case_id", nullable = false, unique = true)
    private LoanCase loanCase;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "decided_by")
    private Employee decidedBy;

    // Which of the case's restructuring scenarios the committee member had
    // selected when they submitted this decision — surfaced to the
    // customer-facing mobile app so it can show which option applied.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "selected_scenario_id")
    private RestructuringScenario selectedScenario;

    @Enumerated(EnumType.STRING)
    @Column(name = "decision_type", nullable = false)
    private DecisionType decisionType;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "committee_name", length = 200)
    private String committeeName;

    @Column(name = "decided_at")
    private LocalDateTime decidedAt;

    @PrePersist
    public void onCreate() {
        if (decidedAt == null) decidedAt = LocalDateTime.now();
    }
}
