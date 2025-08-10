package com.bank.account.repository;

import com.bank.account.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
    long countByCustomerName(String customerName);
    List<Account> findByCustomerName(String customerName);
    Optional<Account> findByAccountNumber(String accountNumber);
}
