package com.replan.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "credit_reports")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CreditReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "case_id", nullable = false, unique = true)
    private LoanCase loanCase;

    @Column(name = "credit_score")
    private Integer creditScore;

    @Column(name = "debt_to_income_ratio", precision = 5, scale = 2)
    private java.math.BigDecimal debtToIncomeRatio;

    @Column(name = "late_payments_count")
    @Builder.Default
    private Integer latePaymentsCount = 0;

    @Column(name = "existing_loans_count")
    @Builder.Default
    private Integer existingLoansCount = 0;

    @Column(name = "reported_at")
    private LocalDateTime reportedAt;

    @PrePersist
    public void onCreate() {
        if (reportedAt == null) reportedAt = LocalDateTime.now();
    }
}
