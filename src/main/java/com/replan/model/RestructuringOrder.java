package com.replan.model;

import com.replan.model.enums.HardshipType;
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

    @Column(name = "requested_term", nullable = false)
    private Integer requestedTerm;

    @Column(name = "customer_reason", nullable = false, columnDefinition = "TEXT")
    private String customerReason;

    @Enumerated(EnumType.STRING)
    @Column(name = "hardship_type", nullable = false)
    private HardshipType hardshipType;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
