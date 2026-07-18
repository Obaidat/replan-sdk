package com.replan.config;

import com.replan.model.*;
import com.replan.model.enums.*;
import com.replan.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner {

    private final EmployeeRepository employeeRepository;
    private final CustomerRepository customerRepository;
    private final LoanRepository loanRepository;
    private final LoanCaseRepository caseRepository;
    private final DecisionRepository decisionRepository;

    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (employeeRepository.count() > 0) {
            log.info("Database already seeded — skipping.");
            return;
        }

        log.info("Seeding database...");
        seedAll();
        log.info("Seeding complete.");
    }

    private void seedAll() {
        String pw = passwordEncoder.encode("password123");

        // ── Employees ──────────────────────────────────────────────────────────
        Employee sara = employeeRepository.save(Employee.builder()
                .fullName("Sara Masri").email("sara.masri@bankjo.com").password(pw)
                .phone("+962 79 123 4567").branch("Amman Main Branch")
                .jobTitle("Senior Credit Officer").role(Role.OFFICER).build());

        Employee omar = employeeRepository.save(Employee.builder()
                .fullName("Omar Freij").email("omar.freij@bankjo.com").password(pw)
                .phone("+962 77 234 5678").branch("Zarqa Branch")
                .jobTitle("Credit Officer").role(Role.OFFICER).build());

        Employee dana = employeeRepository.save(Employee.builder()
                .fullName("Dana Hijazi").email("dana.hijazi@bankjo.com").password(pw)
                .phone("+962 78 345 6789").branch("Amman Main Branch")
                .jobTitle("Committee Head").role(Role.COMMITTEE_HEAD).build());

        // ── Customers ──────────────────────────────────────────────────────────
        Customer c1 = customerRepository.save(Customer.builder()
                .fullName("Ahmed Ali Al-Khatib").nationalId("9871234567")
                .birthDate(LocalDate.of(1985, 3, 15)).employer("Jordan Telecom")
                .email("ahmed.alkhatib@email.com").phone("+962 79 111 2233").build());

        Customer c2 = customerRepository.save(Customer.builder()
                .fullName("Rania Yousef Salameh").nationalId("9872345678")
                .birthDate(LocalDate.of(1990, 7, 22)).employer("Ministry of Health")
                .email("rania.salameh@email.com").phone("+962 77 222 3344").build());

        Customer c3 = customerRepository.save(Customer.builder()
                .fullName("Tariq Ibrahim Nasser").nationalId("9873456789")
                .birthDate(LocalDate.of(1978, 11, 8)).employer("Al-Nasser Trading Co.")
                .email("tariq.nasser@email.com").phone("+962 78 333 4455").build());

        Customer c4 = customerRepository.save(Customer.builder()
                .fullName("Hala Mahmoud Barakat").nationalId("9874567890")
                .birthDate(LocalDate.of(1993, 5, 30)).employer("Aramex Jordan")
                .email("hala.barakat@email.com").phone("+962 79 444 5566").build());

        Customer c5 = customerRepository.save(Customer.builder()
                .fullName("Faisal Khaled Mansour").nationalId("9875678901")
                .birthDate(LocalDate.of(1982, 9, 14)).employer("Self-employed")
                .email("faisal.mansour@email.com").phone("+962 77 555 6677").build());

        Customer c6 = customerRepository.save(Customer.builder()
                .fullName("Nour Ahmad Hamdan").nationalId("9876789012")
                .birthDate(LocalDate.of(1995, 2, 18)).employer("Umniah Mobile")
                .email("nour.hamdan@email.com").phone("+962 78 666 7788").build());

        Customer c7 = customerRepository.save(Customer.builder()
                .fullName("Yousef Samir Khalidi").nationalId("9877890123")
                .birthDate(LocalDate.of(1975, 12, 3)).employer("Jordan Phosphate Mines")
                .email("yousef.khalidi@email.com").phone("+962 79 777 8899").build());

        // History customers
        Customer c8 = customerRepository.save(Customer.builder()
                .fullName("Khaled Nimri").nationalId("9878901234")
                .birthDate(LocalDate.of(1980, 4, 25)).employer("Royal Jordanian Airlines")
                .email("khaled.nimri@email.com").phone("+962 77 888 9900").build());

        Customer c9 = customerRepository.save(Customer.builder()
                .fullName("Mona Shaker Odeh").nationalId("9879012345")
                .birthDate(LocalDate.of(1988, 6, 10)).employer("Jordan University Hospital")
                .email("mona.odeh@email.com").phone("+962 78 999 0011").build());

        Customer c10 = customerRepository.save(Customer.builder()
                .fullName("Samer Wael Zoubi").nationalId("9870123456")
                .birthDate(LocalDate.of(1987, 1, 7)).employer("Hikma Pharmaceuticals")
                .email("samer.zoubi@email.com").phone("+962 79 000 1122").build());

        Customer c11 = customerRepository.save(Customer.builder()
                .fullName("Lina Faris Asmar").nationalId("9871234568")
                .birthDate(LocalDate.of(1992, 8, 19)).employer("Zain Jordan")
                .email("lina.asmar@email.com").phone("+962 77 111 2233").build());

        Customer c12 = customerRepository.save(Customer.builder()
                .fullName("Bassam Nidal Qasim").nationalId("9872345679")
                .birthDate(LocalDate.of(1983, 10, 12)).employer("Arab Bank")
                .email("bassam.qasim@email.com").phone("+962 78 222 3344").build());

        // ── Loans ──────────────────────────────────────────────────────────────
        Loan l1 = loanRepository.save(Loan.builder().customer(c1).accountNumber("LN-2022-001001")
                .loanType(LoanType.PERSONAL).originalAmount(bd("25000")).remainingBalance(bd("18750"))
                .currentInstallment(bd("520")).interestRate(bd("8.5")).termMonths(60)
                .startDate(LocalDate.of(2022, 1, 15)).maturityDate(LocalDate.of(2027, 1, 15)).status(LoanStatus.ACTIVE).build());

        Loan l2 = loanRepository.save(Loan.builder().customer(c2).accountNumber("LN-2021-002002")
                .loanType(LoanType.PERSONAL).originalAmount(bd("35000")).remainingBalance(bd("22400"))
                .currentInstallment(bd("750")).interestRate(bd("9.0")).termMonths(60)
                .startDate(LocalDate.of(2021, 6, 1)).maturityDate(LocalDate.of(2026, 6, 1)).status(LoanStatus.ACTIVE).build());

        Loan l3 = loanRepository.save(Loan.builder().customer(c3).accountNumber("LN-2020-003003")
                .loanType(LoanType.BUSINESS).originalAmount(bd("150000")).remainingBalance(bd("98000"))
                .currentInstallment(bd("3200")).interestRate(bd("7.5")).termMonths(60)
                .startDate(LocalDate.of(2020, 3, 10)).maturityDate(LocalDate.of(2025, 3, 10)).status(LoanStatus.ACTIVE).build());

        Loan l4 = loanRepository.save(Loan.builder().customer(c4).accountNumber("LN-2023-004004")
                .loanType(LoanType.PERSONAL).originalAmount(bd("15000")).remainingBalance(bd("12800"))
                .currentInstallment(bd("380")).interestRate(bd("8.0")).termMonths(48)
                .startDate(LocalDate.of(2023, 2, 20)).maturityDate(LocalDate.of(2027, 2, 20)).status(LoanStatus.ACTIVE).build());

        Loan l5 = loanRepository.save(Loan.builder().customer(c5).accountNumber("LN-2021-005005")
                .loanType(LoanType.BUSINESS).originalAmount(bd("80000")).remainingBalance(bd("51000"))
                .currentInstallment(bd("1850")).interestRate(bd("10.0")).termMonths(60)
                .startDate(LocalDate.of(2021, 9, 5)).maturityDate(LocalDate.of(2026, 9, 5)).status(LoanStatus.ACTIVE).build());

        Loan l6 = loanRepository.save(Loan.builder().customer(c6).accountNumber("LN-2023-006006")
                .loanType(LoanType.EDUCATION).originalAmount(bd("18000")).remainingBalance(bd("15200"))
                .currentInstallment(bd("420")).interestRate(bd("6.5")).termMonths(48)
                .startDate(LocalDate.of(2023, 4, 12)).maturityDate(LocalDate.of(2027, 4, 12)).status(LoanStatus.ACTIVE).build());

        Loan l7 = loanRepository.save(Loan.builder().customer(c7).accountNumber("LN-2019-007007")
                .loanType(LoanType.PERSONAL).originalAmount(bd("50000")).remainingBalance(bd("28000"))
                .currentInstallment(bd("1100")).interestRate(bd("8.5")).termMonths(60)
                .startDate(LocalDate.of(2019, 11, 20)).maturityDate(LocalDate.of(2024, 11, 20)).status(LoanStatus.ACTIVE).build());

        // History loans
        Loan l8 = loanRepository.save(Loan.builder().customer(c8).accountNumber("LN-2020-008008")
                .loanType(LoanType.PERSONAL).originalAmount(bd("45000")).remainingBalance(bd("32000"))
                .currentInstallment(bd("980")).interestRate(bd("9.5")).termMonths(60)
                .startDate(LocalDate.of(2020, 7, 1)).maturityDate(LocalDate.of(2025, 7, 1)).status(LoanStatus.ACTIVE).build());

        Loan l9 = loanRepository.save(Loan.builder().customer(c9).accountNumber("LN-2022-009009")
                .loanType(LoanType.PERSONAL).originalAmount(bd("30000")).remainingBalance(bd("24500"))
                .currentInstallment(bd("650")).interestRate(bd("8.0")).termMonths(60)
                .startDate(LocalDate.of(2022, 3, 15)).maturityDate(LocalDate.of(2027, 3, 15)).status(LoanStatus.ACTIVE).build());

        Loan l10 = loanRepository.save(Loan.builder().customer(c10).accountNumber("LN-2021-010010")
                .loanType(LoanType.BUSINESS).originalAmount(bd("120000")).remainingBalance(bd("78000"))
                .currentInstallment(bd("2600")).interestRate(bd("7.0")).termMonths(60)
                .startDate(LocalDate.of(2021, 5, 20)).maturityDate(LocalDate.of(2026, 5, 20)).status(LoanStatus.ACTIVE).build());

        Loan l11 = loanRepository.save(Loan.builder().customer(c11).accountNumber("LN-2023-011011")
                .loanType(LoanType.PERSONAL).originalAmount(bd("20000")).remainingBalance(bd("17500"))
                .currentInstallment(bd("460")).interestRate(bd("8.5")).termMonths(48)
                .startDate(LocalDate.of(2023, 1, 8)).maturityDate(LocalDate.of(2027, 1, 8)).status(LoanStatus.ACTIVE).build());

        Loan l12 = loanRepository.save(Loan.builder().customer(c12).accountNumber("LN-2020-012012")
                .loanType(LoanType.BUSINESS).originalAmount(bd("200000")).remainingBalance(bd("145000"))
                .currentInstallment(bd("4200")).interestRate(bd("7.5")).termMonths(72)
                .startDate(LocalDate.of(2020, 9, 1)).maturityDate(LocalDate.of(2026, 9, 1)).status(LoanStatus.ACTIVE).build());

        // ── Active Cases (7) ───────────────────────────────────────────────────
        LoanCase case1 = buildCase("APP-2024-0001", c1, l1, sara, CaseStatus.UNDER_REVIEW, CasePriority.HIGH,
                "Customer experiencing significant financial hardship due to business loss. Payment history shows 3 missed installments.");
        addRestructuringOrder(case1, bd("300"), 84, HardshipType.BUSINESS_LOSS,
                "My business suffered significant losses over the past year due to market conditions. I need to reduce my monthly payment to continue managing my family's basic expenses.");
        addDocuments(case1, List.of(
                doc("National ID", "ID", DocumentStatus.VERIFIED),
                doc("Salary Certificate", "SALARY", DocumentStatus.VERIFIED),
                doc("Bank Statement (6 months)", "BANK", DocumentStatus.PENDING),
                doc("Business Loss Evidence", "SUPPORTING", DocumentStatus.REJECTED)));
        addAiAssessment(case1, AiEligibility.ELIGIBLE, 91,
                "Stable employment history",
                "Business instability risk");
        addCreditReport(case1, 680, bd("42.5"), 3, 2);
        addNotes(case1, sara, omar,
                List.of("Initial review complete. Customer hardship appears genuine.",
                        "Requested additional bank statements for verification.",
                        "Documents verified. Ready for decision."));
        caseRepository.save(case1);

        LoanCase case2 = buildCase("APP-2024-0002", c2, l2, omar, CaseStatus.SUBMITTED, CasePriority.MEDIUM,
                null);
        addRestructuringOrder(case2, bd("450"), 72, HardshipType.SALARY_REDUCTION,
                "My salary was reduced by 25% due to company restructuring. The current installment now exceeds 40% of my take-home pay.");
        addDocuments(case2, List.of(
                doc("National ID", "ID", DocumentStatus.VERIFIED),
                doc("Salary Certificate", "SALARY", DocumentStatus.PENDING),
                doc("Employer Letter", "SUPPORTING", DocumentStatus.PENDING)));
        addAiAssessment(case2, AiEligibility.ELIGIBLE, 78,
                "Good payment history before hardship",
                "Short employment history at current employer");
        addCreditReport(case2, 710, bd("38.2"), 1, 1);
        addNotes(case2, omar, null, List.of("Case submitted. Awaiting document verification."));
        caseRepository.save(case2);

        LoanCase case3 = buildCase("APP-2024-0003", c3, l3, sara, CaseStatus.UNDER_REVIEW, CasePriority.HIGH,
                "Large business loan. Customer's trading business affected by import restrictions. Requires committee review.");
        addRestructuringOrder(case3, bd("2100"), 84, HardshipType.BUSINESS_LOSS,
                "Import restrictions have severely impacted our trading business revenue. We need to extend the loan term to avoid defaulting while we restructure our supply chain.");
        addDocuments(case3, List.of(
                doc("National ID", "ID", DocumentStatus.VERIFIED),
                doc("Commercial Registration", "BUSINESS", DocumentStatus.VERIFIED),
                doc("Financial Statements 2023", "FINANCIAL", DocumentStatus.VERIFIED),
                doc("Bank Statement (12 months)", "BANK", DocumentStatus.VERIFIED),
                doc("Trade License", "BUSINESS", DocumentStatus.PENDING)));
        addAiAssessment(case3, AiEligibility.REVIEW_NEEDED, 55,
                "Long credit history",
                "Business revenue significantly down");
        addCreditReport(case3, 640, bd("58.3"), 5, 3);
        addNotes(case3, sara, omar,
                List.of("Large case — escalating to committee for review.",
                        "Committee review scheduled for next week."));
        caseRepository.save(case3);

        LoanCase case4 = buildCase("APP-2024-0004", c4, l4, dana, CaseStatus.NEED_MORE_INFORMATION, CasePriority.LOW,
                "Customer submitted insufficient documentation. Additional proof of hardship required.");
        addRestructuringOrder(case4, bd("250"), 60, HardshipType.MEDICAL_EXPENSES,
                "I was diagnosed with a chronic condition requiring ongoing treatment. Medical expenses have consumed most of my savings and I can no longer afford the current installment.");
        addDocuments(case4, List.of(
                doc("National ID", "ID", DocumentStatus.VERIFIED),
                doc("Medical Reports", "MEDICAL", DocumentStatus.PENDING),
                doc("Medical Bills", "SUPPORTING", DocumentStatus.REJECTED)));
        addAiAssessment(case4, AiEligibility.REVIEW_NEEDED, 62,
                "Medical hardship legitimate",
                "Insufficient documentation");
        addCreditReport(case4, 695, bd("31.4"), 2, 1);
        addNotes(case4, dana, null,
                List.of("Requested updated medical bills and doctor certification.",
                        "Customer has 14 days to provide the required documents."));
        caseRepository.save(case4);

        LoanCase case5 = buildCase("APP-2024-0005", c5, l5, omar, CaseStatus.UNDER_REVIEW, CasePriority.HIGH,
                "Self-employed customer with documented business downturn. Income verification complex.");
        addRestructuringOrder(case5, bd("1200"), 72, HardshipType.BUSINESS_LOSS,
                "My small business faced severe losses due to increased competition and rising costs. Revenue dropped by 60% over the past 8 months.");
        addDocuments(case5, List.of(
                doc("National ID", "ID", DocumentStatus.VERIFIED),
                doc("Business Registration", "BUSINESS", DocumentStatus.VERIFIED),
                doc("Tax Returns 2022-2023", "TAX", DocumentStatus.VERIFIED),
                doc("Bank Statement (12 months)", "BANK", DocumentStatus.PENDING)));
        addAiAssessment(case5, AiEligibility.INELIGIBLE, 38,
                "Business registered and active",
                "Severe income drop");
        addCreditReport(case5, 590, bd("67.8"), 7, 4);
        addNotes(case5, omar, null,
                List.of("AI assessment flags high risk. Manual review required.",
                        "Requested additional income proof."));
        caseRepository.save(case5);

        LoanCase case6 = buildCase("APP-2024-0006", c6, l6, dana, CaseStatus.SUBMITTED, CasePriority.MEDIUM,
                null);
        addRestructuringOrder(case6, bd("280"), 60, HardshipType.JOB_LOSS,
                "I was recently made redundant from my position. I am actively seeking employment but currently have no stable income. I need a payment deferral until I find a new job.");
        addDocuments(case6, List.of(
                doc("National ID", "ID", DocumentStatus.VERIFIED),
                doc("Termination Letter", "SUPPORTING", DocumentStatus.VERIFIED),
                doc("UNRWA Certificate", "SUPPORTING", DocumentStatus.PENDING)));
        addAiAssessment(case6, AiEligibility.ELIGIBLE, 83,
                "Documented job loss",
                "No current income");
        addCreditReport(case6, 730, bd("28.9"), 0, 1);
        addNotes(case6, dana, null, List.of("All documents under review."));
        caseRepository.save(case6);

        LoanCase case7 = buildCase("APP-2024-0007", c7, l7, sara, CaseStatus.UNDER_REVIEW, CasePriority.MEDIUM,
                "Long-standing customer approaching loan maturity. Requesting term extension due to retirement.");
        addRestructuringOrder(case7, bd("750"), 48, HardshipType.OTHER,
                "I am approaching retirement and my income will be reduced significantly. I need to extend the remaining loan term to keep installments manageable on a pension.");
        addDocuments(case7, List.of(
                doc("National ID", "ID", DocumentStatus.VERIFIED),
                doc("Pension Projection Letter", "SUPPORTING", DocumentStatus.VERIFIED),
                doc("Bank Statement (6 months)", "BANK", DocumentStatus.VERIFIED)));
        addAiAssessment(case7, AiEligibility.ELIGIBLE, 88,
                "Long customer relationship",
                "Approaching retirement age");
        addCreditReport(case7, 760, bd("24.1"), 0, 1);
        addNotes(case7, sara, omar,
                List.of("Senior customer, long relationship. High likelihood of approval.",
                        "Confirmed pension documentation is authentic."));
        caseRepository.save(case7);

        // ── History Cases (5) ──────────────────────────────────────────────────
        LoanCase hcase1 = buildCase("APP-2023-0088", c8, l8, sara, CaseStatus.REJECTED, CasePriority.HIGH, null);
        addRestructuringOrder(hcase1, bd("600"), 72, HardshipType.BUSINESS_LOSS, "Business revenue dropped.");
        addAiAssessment(hcase1, AiEligibility.INELIGIBLE, 31,
                null, "Severe debt burden");
        addCreditReport(hcase1, 520, bd("78.5"), 12, 6);
        caseRepository.save(hcase1);
        Decision d1 = Decision.builder().loanCase(hcase1).decidedBy(dana)
                .decisionType(DecisionType.REJECTED)
                .notes("High risk profile. Multiple existing defaults. Restructuring would not be viable.")
                .committeeName("Credit Risk Committee").decidedAt(LocalDateTime.now().minusDays(15)).build();
        decisionRepository.save(d1);

        LoanCase hcase2 = buildCase("APP-2023-0091", c9, l9, omar, CaseStatus.APPROVED, CasePriority.MEDIUM, null);
        addRestructuringOrder(hcase2, bd("420"), 84, HardshipType.MEDICAL_EXPENSES, "Chronic illness expenses.");
        addAiAssessment(hcase2, AiEligibility.ELIGIBLE, 87,
                "Medical hardship documented", "Long recovery timeline");
        addCreditReport(hcase2, 720, bd("33.2"), 1, 2);
        caseRepository.save(hcase2);
        Decision d2 = Decision.builder().loanCase(hcase2).decidedBy(sara)
                .decisionType(DecisionType.APPROVED)
                .notes("Genuine medical hardship. AI recommendation supported. Approved for 84-month extension.")
                .decidedAt(LocalDateTime.now().minusDays(8)).build();
        decisionRepository.save(d2);

        LoanCase hcase3 = buildCase("APP-2023-0095", c10, l10, dana, CaseStatus.APPROVED, CasePriority.HIGH, null);
        addRestructuringOrder(hcase3, bd("1800"), 84, HardshipType.BUSINESS_LOSS, "Market downturn affecting business.");
        addAiAssessment(hcase3, AiEligibility.ELIGIBLE, 74,
                "Strong business fundamentals", "Current revenue decline");
        addCreditReport(hcase3, 695, bd("48.7"), 3, 3);
        caseRepository.save(hcase3);
        Decision d3 = Decision.builder().loanCase(hcase3).decidedBy(dana)
                .decisionType(DecisionType.APPROVED)
                .notes("Business restructuring plan reviewed and approved by committee. Viable long-term prospect.")
                .committeeName("Business Credit Committee").decidedAt(LocalDateTime.now().minusDays(3)).build();
        decisionRepository.save(d3);

        LoanCase hcase4 = buildCase("APP-2023-0102", c11, l11, omar, CaseStatus.REJECTED, CasePriority.LOW, null);
        addRestructuringOrder(hcase4, bd("300"), 60, HardshipType.HIGH_COST_OF_LIVING, "Rising living costs.");
        addAiAssessment(hcase4, AiEligibility.INELIGIBLE, 44,
                null, "Hardship not sufficiently documented");
        addCreditReport(hcase4, 660, bd("51.3"), 4, 2);
        caseRepository.save(hcase4);
        Decision d4 = Decision.builder().loanCase(hcase4).decidedBy(omar)
                .decisionType(DecisionType.REJECTED)
                .notes("Hardship claim does not meet restructuring criteria. Cost of living alone is insufficient basis.")
                .decidedAt(LocalDateTime.now().minusDays(20)).build();
        decisionRepository.save(d4);

        LoanCase hcase5 = buildCase("APP-2023-0110", c12, l12, sara, CaseStatus.APPROVED, CasePriority.HIGH, null);
        addRestructuringOrder(hcase5, bd("3200"), 84, HardshipType.BUSINESS_LOSS, "Major client contracts lost.");
        addAiAssessment(hcase5, AiEligibility.ELIGIBLE, 82,
                "Established business",
                "High loan balance");
        addCreditReport(hcase5, 710, bd("45.2"), 2, 4);
        caseRepository.save(hcase5);
        Decision d5 = Decision.builder().loanCase(hcase5).decidedBy(dana)
                .decisionType(DecisionType.APPROVED)
                .notes("Detailed recovery plan accepted by committee. Assets provide adequate security.")
                .committeeName("Executive Credit Committee").decidedAt(LocalDateTime.now().minusDays(1)).build();
        decisionRepository.save(d5);
    }

    // ── Helpers ────────────────────────────────────────────────────────────────

    private LoanCase buildCase(String appNum, Customer customer, Loan loan, Employee officer,
                                CaseStatus status, CasePriority priority, String summary) {
        LoanCase c = LoanCase.builder()
                .applicationNumber(appNum)
                .customer(customer)
                .loan(loan)
                .assignedOfficer(officer)
                .status(status)
                .priority(priority)
                .build();
        return caseRepository.save(c);
    }

    private void addRestructuringOrder(LoanCase c, BigDecimal installment, int term,
                                        HardshipType hardship, String reason) {
        RestructuringOrder ro = RestructuringOrder.builder()
                .loanCase(c)
                .requestedInstallment(installment)
                .requestedTerm(term)
                .hardshipType(hardship)
                .customerReason(reason)
                .build();
        c.setRestructuringOrder(ro);
    }

    private void addDocuments(LoanCase c, List<Document> docs) {
        docs.forEach(d -> d.setLoanCase(c));
        c.getDocuments().addAll(docs);
    }

    private Document doc(String name, String type, DocumentStatus status) {
        return Document.builder().docName(name).docType(type).status(status).build();
    }

    private void addAiAssessment(LoanCase c, AiEligibility eligibility, int confidence,
                                  String reason, String risk) {
        AiAssessment ai = AiAssessment.builder()
                .loanCase(c)
                .eligibility(eligibility)
                .confidenceScore(confidence)
                .keyReason(reason)
                .potentialRisk(risk)
                .build();
        c.setAiAssessment(ai);
    }

    private void addCreditReport(LoanCase c, int score, BigDecimal dti, int latePayments, int existingLoans) {
        CreditReport cr = CreditReport.builder()
                .loanCase(c)
                .creditScore(score)
                .debtToIncomeRatio(dti)
                .latePaymentsCount(latePayments)
                .existingLoansCount(existingLoans)
                .build();
        c.setCreditReport(cr);
    }

    private void addNotes(LoanCase c, Employee author1, Employee author2, List<String> contents) {
        for (int i = 0; i < contents.size(); i++) {
            Employee author = (i % 2 == 0 || author2 == null) ? author1 : author2;
            CaseNote note = CaseNote.builder()
                    .loanCase(c)
                    .author(author)
                    .content(contents.get(i))
                    .build();
            c.getNotes().add(note);
        }
    }

    private BigDecimal bd(String value) {
        return new BigDecimal(value);
    }
}
