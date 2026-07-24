package com.replan.repository;

import com.replan.web.model.Customer;
import com.replan.web.model.Loan;
import com.replan.web.model.LoanCase;
import com.replan.web.model.enums.CasePriority;
import com.replan.web.model.enums.CaseStatus;
import com.replan.web.model.enums.LoanStatus;
import com.replan.web.model.enums.LoanType;
import com.replan.web.repository.LoanCaseRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class LoanCaseRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private LoanCaseRepository loanCaseRepository;

    private Customer customer(String name, String nationalId) {
        return entityManager.persist(Customer.builder()
                .fullName(name).nationalId(nationalId)
                .birthDate(LocalDate.of(1990, 1, 1))
                .monthlySalary(new BigDecimal("1000"))
                .netSalary(new BigDecimal("800"))
                .build());
    }

    private Loan loan(Customer c, String accountNumber) {
        return entityManager.persist(Loan.builder()
                .customer(c).accountNumber(accountNumber).loanType(LoanType.PERSONAL)
                .originalAmount(new BigDecimal("10000")).remainingBalance(new BigDecimal("8000"))
                .currentInstallment(new BigDecimal("200")).interestRate(new BigDecimal("8.0"))
                .termMonths(48).status(LoanStatus.ACTIVE).build());
    }

    private LoanCase loanCase(String appNumber, Customer c, Loan l, CaseStatus status, CasePriority priority) {
        return entityManager.persist(LoanCase.builder()
                .applicationNumber(appNumber).customer(c).loan(l)
                .status(status).priority(priority).build());
    }

    @Test
    void findActiveCases_excludesTerminalStatusesAndOrdersByPriority() {
        Customer c1 = customer("Alpha One", "N1");
        Customer c2 = customer("Beta Two", "N2");
        Customer c3 = customer("Gamma Three", "N3");

        loanCase("APP-LOW", c1, loan(c1, "ACC-1"), CaseStatus.UNDER_REVIEW, CasePriority.LOW);
        loanCase("APP-HIGH", c2, loan(c2, "ACC-2"), CaseStatus.UNDER_REVIEW, CasePriority.HIGH);
        // Terminal statuses must not appear in the "active" list.
        loanCase("APP-APPROVED", c3, loan(c3, "ACC-3"), CaseStatus.APPROVED, CasePriority.HIGH);
        entityManager.flush();

        Page<LoanCase> result = loanCaseRepository.findActiveCases(
                List.of(CaseStatus.UNDER_REVIEW, CaseStatus.NEED_MORE_INFORMATION),
                null, null, null, "priority", "desc", PageRequest.of(0, 10));

        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent().get(0).getPriority()).isEqualTo(CasePriority.HIGH);
        assertThat(result.getContent())
                .extracting(LoanCase::getApplicationNumber)
                .doesNotContain("APP-APPROVED");
    }

    @Test
    void findActiveCases_filtersBySearchTerm() {
        Customer c1 = customer("Findable Person", "N10");
        Customer c2 = customer("Someone Else", "N11");

        loanCase("APP-SEARCH-1", c1, loan(c1, "ACC-10"), CaseStatus.UNDER_REVIEW, CasePriority.MEDIUM);
        loanCase("APP-SEARCH-2", c2, loan(c2, "ACC-11"), CaseStatus.UNDER_REVIEW, CasePriority.MEDIUM);
        entityManager.flush();

        Page<LoanCase> result = loanCaseRepository.findActiveCases(
                List.of(CaseStatus.UNDER_REVIEW, CaseStatus.NEED_MORE_INFORMATION),
                "%findable%", null, null, "priority", "desc", PageRequest.of(0, 10));

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getCustomer().getFullName()).isEqualTo("Findable Person");
    }

    @Test
    void countByStatusIn_countsOnlyMatchingStatuses() {
        Customer c1 = customer("Person A", "N20");
        Customer c2 = customer("Person B", "N21");
        loanCase("APP-C1", c1, loan(c1, "ACC-20"), CaseStatus.UNDER_REVIEW, CasePriority.LOW);
        loanCase("APP-C2", c2, loan(c2, "ACC-21"), CaseStatus.REJECTED, CasePriority.LOW);
        entityManager.flush();

        long count = loanCaseRepository.countByStatusIn(List.of(CaseStatus.UNDER_REVIEW));

        assertThat(count).isEqualTo(1);
    }
}
