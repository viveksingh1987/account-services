package com.bank.account.reppository;

import com.bank.account.model.Account;
import com.bank.account.repository.AccountRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
public class AccountRepositoryTests {

    @Autowired
    private AccountRepository accountRepository;


    @Test
    void countByCustomerName_returnsCorrectCount() {
        Account acc1 = Account.builder()
                .customerName("Alice")
                .accountAlias("Alias1")
                .accountNumber("ACC001")
                .build();

        Account acc2 = Account.builder()
                .customerName("Alice")
                .accountAlias("Alias2")
                .accountNumber("ACC002")
                .build();

        accountRepository.save(acc1);
        accountRepository.save(acc2);

        long count = accountRepository.countByCustomerName("Alice");

        assertThat(count).isEqualTo(2);
    }

    @Test
    void findByCustomerName_returnsAccounts() {
        Account acc = Account.builder()
                .customerName("Bob")
                .accountAlias("Savings")
                .accountNumber("ACC003")
                .build();

        accountRepository.save(acc);

        List<Account> accounts = accountRepository.findByCustomerName("Bob");

        assertThat(accounts).hasSize(1);
        assertThat(accounts.get(0).getAccountAlias()).isEqualTo("Savings");
    }

    @Test
    void findByAccountNumber_returnsAccount() {
        Account acc = Account.builder()
                .customerName("Charlie")
                .accountAlias("Primary")
                .accountNumber("ACC004")
                .build();

        accountRepository.save(acc);

        Optional<Account> found = accountRepository.findByAccountNumber("ACC004");

        assertThat(found).isPresent();
        assertThat(found.get().getCustomerName()).isEqualTo("Charlie");
    }


    @Test
    void findByAccountNumber_returnsEmptyWhenNotFound() {
        Optional<Account> found = accountRepository.findByAccountNumber("NON_EXISTENT");

        assertThat(found).isEmpty();
    }
}
