package com.replan.mobile.service;

import com.replan.mobile.dto.response.AccountResponse;
import com.replan.mobile.dto.response.HomeDashboardResponse;
import com.replan.customer.Customer;
import com.replan.customer.CustomerAccount;
import com.replan.customer.repository.CustomerAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class MobileHomeService {

    private static final String DEFAULT_CURRENCY = "JOD";
    private static final DateTimeFormatter DATE_LABEL_FORMAT =
            DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.ENGLISH);

    private final CustomerAccountRepository accountRepository;

    @Transactional(readOnly = true)
    public HomeDashboardResponse getDashboard(Customer customer) {
        List<CustomerAccount> accounts = accountRepository.findByCustomerId(customer.getId());

        BigDecimal totalBalance = accounts.stream()
                .map(CustomerAccount::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        // availableBalance falls back to the ledger balance for accounts
        // with no separately tracked holds.
        BigDecimal availableBalance = accounts.stream()
                .map(a -> a.getAvailableBalance() != null ? a.getAvailableBalance() : a.getBalance())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        String currency = accounts.stream().findFirst()
                .map(CustomerAccount::getCurrency).orElse(DEFAULT_CURRENCY);

        return HomeDashboardResponse.builder()
                .customerName(firstName(customer.getFullName()))
                .greeting(greetingForNow())
                .dateLabel(LocalDate.now().format(DATE_LABEL_FORMAT))
                .totalBalance(totalBalance)
                .availableBalance(availableBalance)
                // Not backed by a real transaction ledger — see Customer.monthlySpending.
                .monthlySpending(customer.getMonthlySpending() != null
                        ? customer.getMonthlySpending() : BigDecimal.ZERO)
                .currency(currency)
                .accounts(accounts.stream().map(AccountResponse::from).toList())
                .build();
    }

    private String firstName(String fullName) {
        if (fullName == null || fullName.isBlank()) return fullName;
        return fullName.trim().split("\\s+")[0];
    }

    private String greetingForNow() {
        LocalTime now = LocalTime.now();
        if (now.isBefore(LocalTime.NOON)) return "Good Morning";
        if (now.isBefore(LocalTime.of(18, 0))) return "Good Afternoon";
        return "Good Evening";
    }
}
