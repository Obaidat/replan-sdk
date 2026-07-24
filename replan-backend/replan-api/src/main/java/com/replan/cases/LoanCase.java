package com.replan.cases;

import com.replan.cases.CaseNote;
import com.replan.cases.Decision;
import com.replan.cases.Document;
import com.replan.cases.RestructuringOrder;
import com.replan.customer.Customer;
import com.replan.employee.Employee;
import com.replan.loan.Loan;

import com.replan.ai.model.RestructuringScenario;
import com.replan.cases.enums.CasePriority;
import com.replan.cases.enums.CaseStatus;
import com.replan.cases.enums.RestructuringType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
    name = "cases",
    indexes = {
        @Index(name = "idx_case_app_number", columnList = "application_number"),
        @Index(name = "idx_case_status", columnList = "status"),
        @Index(name = "idx_case_priority", columnList = "priority")
    }
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LoanCase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "application_number", nullable = false, unique = true)
    private String applicationNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "loan_id", nullable = false)
    private Loan loan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_officer_id")
    private Employee assignedOfficer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CaseStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CasePriority priority;

    @Enumerated(EnumType.STRING)
    @Column(name = "restructuring_type")
    private RestructuringType restructuringType;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToOne(mappedBy = "loanCase", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private RestructuringOrder restructuringOrder;

    @OneToMany(mappedBy = "loanCase", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Document> documents = new ArrayList<>();

    // Oldest first: the Case Details page appends new notes to the end of
    // the list, so the persistence order has to match what the UI renders.
    @OneToMany(mappedBy = "loanCase", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @OrderBy("createdAt ASC, id ASC")
    @Builder.Default
    private List<CaseNote> notes = new ArrayList<>();

    @OneToMany(mappedBy = "loanCase", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<RestructuringScenario> restructuringScenarios = new ArrayList<>();

    @OneToOne(mappedBy = "loanCase", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Decision decision;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
