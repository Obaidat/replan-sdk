package com.replan.customer;

import com.replan.customer.Customer;
import com.replan.loan.Loan;

import com.replan.customer.enums.AccountType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * A customer-facing bank account (current/savings) backing the mobile Home
 * dashboard. Distinct from {@link Loan}: loans are what gets restructured,
 * accounts are just where the customer's own money sits.
 */
@Entity
@Table(name = "customer_accounts")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CustomerAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "masked_number", nullable = false, length = 30)
    private String maskedNumber;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal balance;

    // Ledger balance minus holds. Nullable — when unset, callers should
    // treat it as equal to balance (no holds modeled yet).
    @Column(name = "available_balance", precision = 15, scale = 2)
    private BigDecimal availableBalance;

    @Column(nullable = false, length = 3)
    @Builder.Default
    private String currency = "JOD";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountType type;
}
