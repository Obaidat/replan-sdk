package com.replan.config;

import com.replan.cases.service.DocumentUrlService;

import com.replan.ai.model.RestructuringScenario;
import com.replan.cases.*;
import com.replan.customer.*;
import com.replan.loan.*;
import com.replan.employee.*;
import com.replan.cases.enums.*;
import com.replan.customer.enums.*;
import com.replan.loan.enums.*;
import com.replan.employee.enums.*;
import com.replan.cases.repository.*;
import com.replan.customer.repository.*;
import com.replan.loan.repository.*;
import com.replan.employee.repository.*;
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
    private final CustomerAccountRepository accountRepository;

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
                .email("ahmed.alkhatib@email.com").phone("+962 79 111 2233")
                .monthlySalary(bd("950")).netSalary(bd("760")).build());

        Customer c2 = customerRepository.save(Customer.builder()
                .fullName("Rania Yousef Salameh").nationalId("9872345678")
                .birthDate(LocalDate.of(1990, 7, 22)).employer("Ministry of Health")
                .email("rania.salameh@email.com").phone("+962 77 222 3344")
                .monthlySalary(bd("1200")).netSalary(bd("960")).build());

        Customer c3 = customerRepository.save(Customer.builder()
                .fullName("Tariq Ibrahim Nasser").nationalId("9873456789")
                .birthDate(LocalDate.of(1978, 11, 8)).employer("Al-Nasser Trading Co.")
                .email("tariq.nasser@email.com").phone("+962 78 333 4455")
                .monthlySalary(bd("4200")).netSalary(bd("3400")).build());

        Customer c4 = customerRepository.save(Customer.builder()
                .fullName("Hala Mahmoud Barakat").nationalId("9874567890")
                .birthDate(LocalDate.of(1993, 5, 30)).employer("Aramex Jordan")
                .email("hala.barakat@email.com").phone("+962 79 444 5566")
                .monthlySalary(bd("700")).netSalary(bd("570")).build());

        Customer c5 = customerRepository.save(Customer.builder()
                .fullName("Faisal Khaled Mansour").nationalId("9875678901")
                .birthDate(LocalDate.of(1982, 9, 14)).employer("Self-employed")
                .email("faisal.mansour@email.com").phone("+962 77 555 6677")
                .monthlySalary(bd("2600")).netSalary(bd("2080")).build());

        Customer c6 = customerRepository.save(Customer.builder()
                .fullName("Nour Ahmad Hamdan").nationalId("9876789012")
                .birthDate(LocalDate.of(1995, 2, 18)).employer("Umniah Mobile")
                .email("nour.hamdan@email.com").phone("+962 78 666 7788")
                .monthlySalary(bd("750")).netSalary(bd("610")).build());

        Customer c7 = customerRepository.save(Customer.builder()
                .fullName("Yousef Samir Khalidi").nationalId("9877890123")
                .birthDate(LocalDate.of(1975, 12, 3)).employer("Jordan Phosphate Mines")
                .email("yousef.khalidi@email.com").phone("+962 79 777 8899")
                .monthlySalary(bd("1800")).netSalary(bd("1440")).build());

        // History customers
        Customer c8 = customerRepository.save(Customer.builder()
                .fullName("Khaled Nimri").nationalId("9878901234")
                .birthDate(LocalDate.of(1980, 4, 25)).employer("Royal Jordanian Airlines")
                .email("khaled.nimri@email.com").phone("+962 77 888 9900")
                .monthlySalary(bd("1500")).netSalary(bd("1200")).build());

        Customer c9 = customerRepository.save(Customer.builder()
                .fullName("Mona Shaker Odeh").nationalId("9879012345")
                .birthDate(LocalDate.of(1988, 6, 10)).employer("Jordan University Hospital")
                .email("mona.odeh@email.com").phone("+962 78 999 0011")
                .monthlySalary(bd("1100")).netSalary(bd("890")).build());

        Customer c10 = customerRepository.save(Customer.builder()
                .fullName("Samer Wael Zoubi").nationalId("9870123456")
                .birthDate(LocalDate.of(1987, 1, 7)).employer("Hikma Pharmaceuticals")
                .email("samer.zoubi@email.com").phone("+962 79 000 1122")
                .monthlySalary(bd("3200")).netSalary(bd("2560")).build());

        Customer c11 = customerRepository.save(Customer.builder()
                .fullName("Lina Faris Asmar").nationalId("9871234568")
                .birthDate(LocalDate.of(1992, 8, 19)).employer("Zain Jordan")
                .email("lina.asmar@email.com").phone("+962 77 111 2233")
                .monthlySalary(bd("900")).netSalary(bd("730")).build());

        Customer c12 = customerRepository.save(Customer.builder()
                .fullName("Bassam Nidal Qasim").nationalId("9872345679")
                .birthDate(LocalDate.of(1983, 10, 12)).employer("Arab Bank")
                .email("bassam.qasim@email.com").phone("+962 78 222 3344")
                .monthlySalary(bd("5200")).netSalary(bd("4160")).build());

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

        // ── Mobile: bank accounts + monthly spending (Home dashboard) ────────────
        // Only the 7 "active" customers get seeded accounts — plenty to
        // exercise the mobile flows end to end without bloating every one
        // of the 12 seeded customers.
        seedCustomerAccounts(c1, bd("1500.00"), bd("4200.00"), bd("380.00"));
        seedCustomerAccounts(c2, bd("1900.00"), bd("5300.00"), bd("480.00"));
        seedCustomerAccounts(c3, bd("6800.00"), bd("19000.00"), bd("1700.00"));
        seedCustomerAccounts(c4, bd("1100.00"), bd("3100.00"), bd("290.00"));
        seedCustomerAccounts(c5, bd("4100.00"), bd("11500.00"), bd("1050.00"));
        seedCustomerAccounts(c6, bd("1200.00"), bd("3400.00"), bd("310.00"));
        seedCustomerAccounts(c7, bd("2850.00"), bd("8000.00"), bd("730.00"));

        // ── Active Cases (7) ───────────────────────────────────────────────────
        LoanCase case1 = buildCase("APP-2024-0001", c1, l1, sara, CaseStatus.UNDER_REVIEW, CasePriority.HIGH,
                RestructuringType.EASY_PAY);
        addRestructuringOrder(case1, bd("300"), 60, 84, "Term extension", HardshipType.BUSINESS_LOSS,
                "My business suffered significant losses over the past year due to market conditions. I need to reduce my monthly payment to continue managing my family's basic expenses.");
        addStandardDocuments(case1, DocumentStatus.VERIFIED, DocumentStatus.PENDING, DocumentStatus.VERIFIED);
        addRestructuringScenarios(case1, List.of(
                scenario("Extended Term", bd("199.50"), 96, bd("19152.00"),
                        "Lowers the monthly installment the most by extending the repayment term.", false),
                scenario("Balanced Restructure", bd("300.00"), 84, bd("25200.00"),
                        "Balances a manageable installment with a moderate term extension.", true),
                scenario("Fast Payoff", bd("450.75"), 48, bd("21636.00"),
                        "Clears the balance fastest at a higher monthly installment.", false)));
        addNotes(case1, sara, omar,
                List.of("Initial review complete. Customer hardship appears genuine.",
                        "Requested additional bank statements for verification.",
                        "Documents verified. Ready for decision."));
        caseRepository.save(case1);

        LoanCase case2 = buildCase("APP-2024-0002", c2, l2, omar, CaseStatus.UNDER_REVIEW, CasePriority.MEDIUM,
                RestructuringType.FAST_PAY);
        addRestructuringOrder(case2, bd("450"), 60, 72, "Term extension", HardshipType.SALARY_REDUCTION,
                "My salary was reduced by 25% due to company restructuring. The current installment now exceeds 40% of my take-home pay.");
        addStandardDocuments(case2, DocumentStatus.VERIFIED, DocumentStatus.PENDING, DocumentStatus.PENDING);
        addRestructuringScenarios(case2, List.of(
                scenario("Extended Term", bd("310.00"), 84, bd("26040.00"),
                        "Lowers the monthly installment the most by extending the repayment term.", false),
                scenario("Balanced Restructure", bd("450.00"), 72, bd("32400.00"),
                        "Balances a manageable installment with a moderate term extension.", true),
                scenario("Fast Payoff", bd("620.00"), 42, bd("26040.00"),
                        "Clears the balance fastest at a higher monthly installment.", false)));
        addNotes(case2, omar, null, List.of("Case submitted. Awaiting document verification."));
        caseRepository.save(case2);

        LoanCase case3 = buildCase("APP-2024-0003", c3, l3, sara, CaseStatus.UNDER_REVIEW, CasePriority.HIGH,
                RestructuringType.EASY_PAY);
        addRestructuringOrder(case3, bd("2100"), 60, 84, "Term extension", HardshipType.BUSINESS_LOSS,
                "Import restrictions have severely impacted our trading business revenue. We need to extend the loan term to avoid defaulting while we restructure our supply chain.");
        addStandardDocuments(case3, DocumentStatus.VERIFIED, DocumentStatus.VERIFIED, DocumentStatus.PENDING);
        addRestructuringScenarios(case3, List.of(
                scenario("Extended Term", bd("1450.00"), 96, bd("139200.00"),
                        "Lowers the monthly installment the most by extending the repayment term.", false),
                scenario("Balanced Restructure", bd("2100.00"), 84, bd("176400.00"),
                        "Balances a manageable installment with a moderate term extension.", true),
                scenario("Fast Payoff", bd("2950.00"), 48, bd("141600.00"),
                        "Clears the balance fastest at a higher monthly installment.", false)));
        addNotes(case3, sara, omar,
                List.of("Large case — escalating to committee for review.",
                        "Committee review scheduled for next week."));
        caseRepository.save(case3);

        LoanCase case4 = buildCase("APP-2024-0004", c4, l4, dana, CaseStatus.NEED_MORE_INFORMATION, CasePriority.LOW,
                RestructuringType.FAST_PAY);
        addRestructuringOrder(case4, bd("250"), 48, 60, "Term extension", HardshipType.MEDICAL_EXPENSES,
                "I was diagnosed with a chronic condition requiring ongoing treatment. Medical expenses have consumed most of my savings and I can no longer afford the current installment.");
        addStandardDocuments(case4, DocumentStatus.VERIFIED, DocumentStatus.REJECTED, DocumentStatus.PENDING);
        addRestructuringScenarios(case4, List.of(
                scenario("Extended Term", bd("180.00"), 72, bd("12960.00"),
                        "Lowers the monthly installment the most by extending the repayment term.", false),
                scenario("Balanced Restructure", bd("250.00"), 60, bd("15000.00"),
                        "Balances a manageable installment with a moderate term extension.", true),
                scenario("Fast Payoff", bd("340.00"), 36, bd("12240.00"),
                        "Clears the balance fastest at a higher monthly installment.", false)));
        addNotes(case4, dana, null,
                List.of("Requested updated medical bills and doctor certification.",
                        "Customer has 14 days to provide the required documents."));
        caseRepository.save(case4);

        LoanCase case5 = buildCase("APP-2024-0005", c5, l5, omar, CaseStatus.UNDER_REVIEW, CasePriority.HIGH,
                RestructuringType.EASY_PAY);
        addRestructuringOrder(case5, bd("1200"), 60, 72, "Term extension", HardshipType.BUSINESS_LOSS,
                "My small business faced severe losses due to increased competition and rising costs. Revenue dropped by 60% over the past 8 months.");
        addStandardDocuments(case5, DocumentStatus.VERIFIED, DocumentStatus.PENDING, DocumentStatus.VERIFIED);
        addRestructuringScenarios(case5, List.of(
                scenario("Extended Term", bd("820.00"), 96, bd("78720.00"),
                        "Lowers the monthly installment the most by extending the repayment term.", false),
                scenario("Balanced Restructure", bd("1200.00"), 72, bd("86400.00"),
                        "Balances a manageable installment with a moderate term extension.", true),
                scenario("Fast Payoff", bd("1680.00"), 42, bd("70560.00"),
                        "Clears the balance fastest at a higher monthly installment.", false)));
        addNotes(case5, omar, null,
                List.of("Manual review required given the severity of the income drop.",
                        "Requested additional income proof."));
        caseRepository.save(case5);

        LoanCase case6 = buildCase("APP-2024-0006", c6, l6, dana, CaseStatus.UNDER_REVIEW, CasePriority.MEDIUM,
                RestructuringType.FAST_PAY);
        addRestructuringOrder(case6, bd("280"), 48, 60, "Payment deferral", HardshipType.JOB_LOSS,
                "I was recently made redundant from my position. I am actively seeking employment but currently have no stable income. I need a payment deferral until I find a new job.");
        addStandardDocuments(case6, DocumentStatus.VERIFIED, DocumentStatus.VERIFIED, DocumentStatus.PENDING);
        addRestructuringScenarios(case6, List.of(
                scenario("Extended Term", bd("205.00"), 72, bd("14760.00"),
                        "Lowers the monthly installment the most by extending the repayment term.", false),
                scenario("Balanced Restructure", bd("280.00"), 60, bd("16800.00"),
                        "Balances a manageable installment with a moderate term extension.", true),
                scenario("Fast Payoff", bd("375.00"), 36, bd("13500.00"),
                        "Clears the balance fastest at a higher monthly installment.", false)));
        addNotes(case6, dana, null, List.of("All documents under review."));
        caseRepository.save(case6);

        LoanCase case7 = buildCase("APP-2024-0007", c7, l7, sara, CaseStatus.UNDER_REVIEW, CasePriority.MEDIUM,
                RestructuringType.EASY_PAY);
        addRestructuringOrder(case7, bd("750"), 36, 48, "Term extension", HardshipType.OTHER,
                "I am approaching retirement and my income will be reduced significantly. I need to extend the remaining loan term to keep installments manageable on a pension.");
        addStandardDocuments(case7, DocumentStatus.VERIFIED, DocumentStatus.VERIFIED, DocumentStatus.VERIFIED);
        addRestructuringScenarios(case7, List.of(
                scenario("Extended Term", bd("520.00"), 60, bd("31200.00"),
                        "Lowers the monthly installment the most by extending the repayment term.", false),
                scenario("Balanced Restructure", bd("750.00"), 48, bd("36000.00"),
                        "Balances a manageable installment with a moderate term extension.", true),
                scenario("Fast Payoff", bd("980.00"), 30, bd("29400.00"),
                        "Clears the balance fastest at a higher monthly installment.", false)));
        addNotes(case7, sara, omar,
                List.of("Senior customer, long relationship. High likelihood of approval.",
                        "Confirmed pension documentation is authentic."));
        caseRepository.save(case7);

        // ── History Cases (5) ──────────────────────────────────────────────────
        LoanCase hcase1 = buildCase("APP-2023-0088", c8, l8, sara, CaseStatus.REJECTED, CasePriority.HIGH,
                RestructuringType.EASY_PAY);
        addRestructuringOrder(hcase1, bd("600"), 60, 72, "Term extension", HardshipType.BUSINESS_LOSS,
                "Business revenue dropped.");
        addStandardDocuments(hcase1, DocumentStatus.VERIFIED, DocumentStatus.REJECTED, DocumentStatus.VERIFIED);
        addRestructuringScenarios(hcase1, List.of(
                scenario("Extended Term", bd("430.00"), 84, bd("36120.00"),
                        "Lowers the monthly installment the most by extending the repayment term.", false),
                scenario("Balanced Restructure", bd("600.00"), 72, bd("43200.00"),
                        "Balances a manageable installment with a moderate term extension.", true),
                scenario("Fast Payoff", bd("820.00"), 42, bd("34440.00"),
                        "Clears the balance fastest at a higher monthly installment.", false)));
        caseRepository.save(hcase1);
        Decision d1 = Decision.builder().loanCase(hcase1).decidedBy(dana)
                .decisionType(DecisionType.REJECTED)
                .notes("High risk profile. Multiple existing defaults. Restructuring would not be viable.")
                .committeeName("Amman Main Branch Committee").decidedAt(LocalDateTime.now().minusDays(15)).build();
        decisionRepository.save(d1);

        LoanCase hcase2 = buildCase("APP-2023-0091", c9, l9, omar, CaseStatus.APPROVED, CasePriority.MEDIUM,
                RestructuringType.FAST_PAY);
        addRestructuringOrder(hcase2, bd("420"), 60, 84, "Term extension", HardshipType.MEDICAL_EXPENSES,
                "Chronic illness expenses.");
        addStandardDocuments(hcase2, DocumentStatus.VERIFIED, DocumentStatus.VERIFIED, DocumentStatus.VERIFIED);
        addRestructuringScenarios(hcase2, List.of(
                scenario("Extended Term", bd("290.00"), 96, bd("27840.00"),
                        "Lowers the monthly installment the most by extending the repayment term.", false),
                scenario("Balanced Restructure", bd("420.00"), 84, bd("35280.00"),
                        "Balances a manageable installment with a moderate term extension.", true),
                scenario("Fast Payoff", bd("580.00"), 48, bd("27840.00"),
                        "Clears the balance fastest at a higher monthly installment.", false)));
        caseRepository.save(hcase2);
        Decision d2 = Decision.builder().loanCase(hcase2).decidedBy(sara)
                .decisionType(DecisionType.APPROVED)
                .notes("Genuine medical hardship. Approved for an 84-month extension.")
                .selectedScenario(hcase2.getRestructuringScenarios().get(1))
                .decidedAt(LocalDateTime.now().minusDays(8)).build();
        decisionRepository.save(d2);

        LoanCase hcase3 = buildCase("APP-2023-0095", c10, l10, dana, CaseStatus.APPROVED, CasePriority.HIGH,
                RestructuringType.EASY_PAY);
        addRestructuringOrder(hcase3, bd("1800"), 60, 84, "Term extension", HardshipType.BUSINESS_LOSS,
                "Market downturn affecting business.");
        addStandardDocuments(hcase3, DocumentStatus.VERIFIED, DocumentStatus.VERIFIED, DocumentStatus.VERIFIED);
        addRestructuringScenarios(hcase3, List.of(
                scenario("Extended Term", bd("1250.00"), 96, bd("120000.00"),
                        "Lowers the monthly installment the most by extending the repayment term.", false),
                scenario("Balanced Restructure", bd("1800.00"), 84, bd("151200.00"),
                        "Balances a manageable installment with a moderate term extension.", true),
                scenario("Fast Payoff", bd("2500.00"), 48, bd("120000.00"),
                        "Clears the balance fastest at a higher monthly installment.", false)));
        caseRepository.save(hcase3);
        Decision d3 = Decision.builder().loanCase(hcase3).decidedBy(dana)
                .decisionType(DecisionType.APPROVED)
                .notes("Business restructuring plan reviewed and approved by committee. Viable long-term prospect.")
                .committeeName("Amman Main Branch Committee")
                .selectedScenario(hcase3.getRestructuringScenarios().get(1))
                .decidedAt(LocalDateTime.now().minusDays(3)).build();
        decisionRepository.save(d3);

        LoanCase hcase4 = buildCase("APP-2023-0102", c11, l11, omar, CaseStatus.REJECTED, CasePriority.LOW,
                RestructuringType.FAST_PAY);
        addRestructuringOrder(hcase4, bd("300"), 36, 60, "Term extension", HardshipType.HIGH_COST_OF_LIVING,
                "Rising living costs.");
        addStandardDocuments(hcase4, DocumentStatus.VERIFIED, DocumentStatus.REJECTED, DocumentStatus.PENDING);
        addRestructuringScenarios(hcase4, List.of(
                scenario("Extended Term", bd("210.00"), 72, bd("15120.00"),
                        "Lowers the monthly installment the most by extending the repayment term.", false),
                scenario("Balanced Restructure", bd("300.00"), 60, bd("18000.00"),
                        "Balances a manageable installment with a moderate term extension.", true),
                scenario("Fast Payoff", bd("410.00"), 36, bd("14760.00"),
                        "Clears the balance fastest at a higher monthly installment.", false)));
        caseRepository.save(hcase4);
        Decision d4 = Decision.builder().loanCase(hcase4).decidedBy(omar)
                .decisionType(DecisionType.REJECTED)
                .notes("Hardship claim does not meet restructuring criteria. Cost of living alone is insufficient basis.")
                .decidedAt(LocalDateTime.now().minusDays(20)).build();
        decisionRepository.save(d4);

        LoanCase hcase5 = buildCase("APP-2023-0110", c12, l12, sara, CaseStatus.APPROVED, CasePriority.HIGH,
                RestructuringType.EASY_PAY);
        addRestructuringOrder(hcase5, bd("3200"), 60, 84, "Term extension", HardshipType.BUSINESS_LOSS,
                "Major client contracts lost.");
        addStandardDocuments(hcase5, DocumentStatus.VERIFIED, DocumentStatus.VERIFIED, DocumentStatus.VERIFIED);
        addRestructuringScenarios(hcase5, List.of(
                scenario("Extended Term", bd("2200.00"), 96, bd("211200.00"),
                        "Lowers the monthly installment the most by extending the repayment term.", false),
                scenario("Balanced Restructure", bd("3200.00"), 84, bd("268800.00"),
                        "Balances a manageable installment with a moderate term extension.", true),
                scenario("Fast Payoff", bd("4450.00"), 48, bd("213600.00"),
                        "Clears the balance fastest at a higher monthly installment.", false)));
        caseRepository.save(hcase5);
        Decision d5 = Decision.builder().loanCase(hcase5).decidedBy(dana)
                .decisionType(DecisionType.APPROVED)
                .notes("Detailed recovery plan accepted by committee. Assets provide adequate security.")
                .committeeName("Amman Main Branch Committee")
                .selectedScenario(hcase5.getRestructuringScenarios().get(1))
                .decidedAt(LocalDateTime.now().minusDays(1)).build();
        decisionRepository.save(d5);
    }

    // ── Helpers ────────────────────────────────────────────────────────────────

    private LoanCase buildCase(String appNum, Customer customer, Loan loan, Employee officer,
                                CaseStatus status, CasePriority priority, RestructuringType restructuringType) {
        LoanCase c = LoanCase.builder()
                .applicationNumber(appNum)
                .customer(customer)
                .loan(loan)
                .assignedOfficer(officer)
                .status(status)
                .priority(priority)
                .restructuringType(restructuringType)
                .build();
        return caseRepository.save(c);
    }

    private void addRestructuringOrder(LoanCase c, BigDecimal installment, int currentTermMonths,
                                        int requestedTermMonths, String restructureType,
                                        HardshipType hardship, String reason) {
        RestructuringOrder ro = RestructuringOrder.builder()
                .loanCase(c)
                .requestedInstallment(installment)
                .currentTermMonths(currentTermMonths)
                .requestedTermMonths(requestedTermMonths)
                .restructureType(restructureType)
                .hardshipType(hardship)
                .reasonText(reason)
                .build();
        c.setRestructuringOrder(ro);
    }

    // Every case exposes exactly these 3 documents, per the committee
    // workflow contract — see backend-integration-report.md §4/§5.
    private void addStandardDocuments(LoanCase c, DocumentStatus salaryStatus,
                                       DocumentStatus supportingStatus, DocumentStatus crifStatus) {
        List<Document> docs = List.of(
                doc(c, "Salary Statement", salaryStatus),
                doc(c, "Supporting Document", supportingStatus),
                doc(c, "CRIF Document", crifStatus));
        docs.forEach(d -> d.setLoanCase(c));
        c.getDocuments().addAll(docs);
    }

    private Document doc(LoanCase c, String name, DocumentStatus status) {
        // Mock S3 object key; resolved into a real (signed, if AWS is
        // configured) URL at read time by DocumentUrlService.
        String storageKey = "cases/" + c.getApplicationNumber() + "/" + name.replace(" ", "-") + ".pdf";
        return Document.builder().name(name).status(status).storageKey(storageKey).build();
    }

    private void addRestructuringScenarios(LoanCase c, List<RestructuringScenario> scenarios) {
        scenarios.forEach(s -> s.setLoanCase(c));
        c.getRestructuringScenarios().addAll(scenarios);
    }

    private RestructuringScenario scenario(
            String name,
            BigDecimal monthlyInstallment,
            int loanDurationMonths,
            BigDecimal totalPayment,
            String description,
            boolean feasible) {

        BigDecimal principal =
                monthlyInstallment.multiply(BigDecimal.valueOf(loanDurationMonths));

        BigDecimal totalInterest = totalPayment.subtract(principal);

        return RestructuringScenario.builder()
                .name(name)
                .monthlyInstallment(monthlyInstallment)
                .loanDurationMonths(loanDurationMonths)
                .loanEndDate(LocalDate.now().plusMonths(loanDurationMonths))
                .totalInterest(totalInterest)
                .totalPayment(totalPayment)
                .feasible(feasible)
                .notes(description)
                .build();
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

    // Mobile Home dashboard — see CustomerAccount / Customer.monthlySpending.
    private void seedCustomerAccounts(
            Customer customer, BigDecimal currentBalance, BigDecimal savingsBalance, BigDecimal monthlySpending) {
        customer.setMonthlySpending(monthlySpending);
        customerRepository.save(customer);

        accountRepository.save(CustomerAccount.builder()
                .customer(customer).name("Current Account")
                .maskedNumber(maskedAccountNumber(customer.getId(), 1))
                .balance(currentBalance).availableBalance(currentBalance)
                .currency("JOD").type(AccountType.CURRENT).build());

        accountRepository.save(CustomerAccount.builder()
                .customer(customer).name("Savings Account")
                .maskedNumber(maskedAccountNumber(customer.getId(), 2))
                .balance(savingsBalance).availableBalance(savingsBalance)
                .currency("JOD").type(AccountType.SAVINGS).build());
    }

    private String maskedAccountNumber(Long customerId, int accountSeq) {
        return "•••• " + String.format("%04d", (customerId * 10 + accountSeq) % 10000);
    }
}
