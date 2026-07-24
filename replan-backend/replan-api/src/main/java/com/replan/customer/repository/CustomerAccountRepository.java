package com.replan.customer.repository;

import com.replan.customer.CustomerAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerAccountRepository extends JpaRepository<CustomerAccount, Long> {
    List<CustomerAccount> findByCustomerId(Long customerId);
}
