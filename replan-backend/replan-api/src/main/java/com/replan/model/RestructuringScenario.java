package com.replan.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "restructuring_scenarios")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RestructuringScenario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "case_id", nullable = false)
    private LoanCase loanCase;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "monthly_installment", nullable = false, precision = 15, scale = 2)
    private BigDecimal monthlyInstallment;

    @Column(name = "term_months", nullable = false)
    private Integer termMonths;

    @Column(name = "total_repayment", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalRepayment;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    @Builder.Default
    private boolean recommended = false;
}
