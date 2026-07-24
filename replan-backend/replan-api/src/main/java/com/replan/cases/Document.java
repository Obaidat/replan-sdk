package com.replan.cases;

import com.replan.cases.LoanCase;
import com.replan.cases.service.DocumentUrlService;

import com.replan.cases.enums.DocumentStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "documents")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "case_id", nullable = false)
    private LoanCase loanCase;

    @Column(name = "doc_name", nullable = false, length = 200)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private DocumentStatus status = DocumentStatus.PENDING;

    // The object key of the underlying file (e.g. an S3 key). Resolved into
    // an actual openable URL at read time by DocumentUrlService — a signed
    // URL when AWS S3 is configured, otherwise the raw key as a mock path.
    @Column(name = "storage_key", length = 500)
    private String storageKey;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
