package com.replan.customer;

import com.replan.cases.LoanCase;
import com.replan.config.DataLoader;
import com.replan.customer.CustomerAccount;
import com.replan.loan.Loan;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "customers", uniqueConstraints = {
        @UniqueConstraint(columnNames = "national_id")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(name = "national_id", nullable = false, unique = true, length = 20)
    private String nationalId;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(length = 150)
    private String employer;

    @Column(name = "monthly_salary", precision = 15, scale = 2)
    private BigDecimal monthlySalary;

    // Net (take-home) salary after deductions — distinct from monthlySalary
    // (gross). Additive column; Hibernate ddl-auto=update creates it on
    // existing tables without touching current data (see application.properties).
    @Column(name = "net_salary", precision = 15, scale = 2)
    private BigDecimal netSalary;

    @Column(length = 120)
    private String email;

    @Column(length = 20)
    private String phone;

    // Mobile Home dashboard only. Not backed by a real transaction ledger —
    // this system doesn't model transactions/statements anywhere yet, so
    // this is a stored, demo-seeded figure like the rest of DataLoader's
    // data. Wire to a real spending aggregate once a ledger exists.
    @Column(name = "monthly_spending", precision = 15, scale = 2)
    private BigDecimal monthlySpending;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Loan> loans = new ArrayList<>();

    @OneToMany(mappedBy = "customer", fetch = FetchType.LAZY)
    @Builder.Default
    private List<LoanCase> cases = new ArrayList<>();

    @OneToMany(mappedBy = "customer", fetch = FetchType.LAZY)
    @Builder.Default
    private List<CustomerAccount> accounts = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
    }
}
