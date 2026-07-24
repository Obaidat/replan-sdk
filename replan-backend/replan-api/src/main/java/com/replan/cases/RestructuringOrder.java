package com.replan.cases;

import com.replan.cases.LoanCase;

import com.replan.cases.enums.HardshipType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "restructuring_orders")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RestructuringOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "case_id", nullable = false, unique = true)
    private LoanCase loanCase;

    @Column(name = "requested_installment", nullable = false, precision = 15, scale = 2)
    private BigDecimal requestedInstallment;

    @Column(name = "current_term_months", nullable = false)
    private Integer currentTermMonths;

    @Column(name = "requested_term_months", nullable = false)
    private Integer requestedTermMonths;

    // Free-text label today (e.g. "Term extension"); candidate for a formal
    // enum if the set of restructure types turns out to be fixed.
    @Column(name = "restructure_type", nullable = false, length = 100)
    private String restructureType;

    @Enumerated(EnumType.STRING)
    @Column(name = "hardship_type", nullable = false)
    private HardshipType hardshipType;

    @Column(name = "reason_text", nullable = false, columnDefinition = "TEXT")
    private String reasonText;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
