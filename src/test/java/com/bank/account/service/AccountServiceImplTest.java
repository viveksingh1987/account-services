package com.bank.account.service;

import com.bank.account.dto.AccountRequest;
import com.bank.account.dto.AccountResponse;
import com.bank.account.exception.*;
import com.bank.account.model.Account;
import com.bank.account.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class AccountServiceImplTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountServiceImpl accountService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    private AccountRequest createValidRequest() {
        AccountRequest request = new AccountRequest();
        request.setCustomerName("John Doe");
        request.setAccountAlias("savings");
        return request;
    }

    private Account createAccountEntity(Long id, String customerName, String alias, String accountNumber) {
        return Account.builder()
                .id(id)
                .customerName(customerName)
                .accountAlias(alias)
                .accountNumber(accountNumber)
                .build();
    }

    @Nested
    class CreateAccountTests {
        @Test
        void createAccount_Success() {

            AccountRequest request = createValidRequest();

            when(accountRepository.countByCustomerName(request.getCustomerName()))
                    .thenReturn(2L);

            Account savedAccount = createAccountEntity(1L,
                    request.getCustomerName(),
                    request.getAccountAlias(),
                    "uuid-12334");

            when(accountRepository.save(any(Account.class))).thenReturn(savedAccount);


            AccountResponse response = accountService.createAccount(request);
            assertNotNull(response);
            assertEquals(savedAccount.getId(), response.getId());
            assertEquals(savedAccount.getCustomerName(), response.getCustomerName());
            assertEquals(savedAccount.getAccountAlias(), response.getAccountAlias());
            assertEquals(savedAccount.getAccountNumber(), response.getAccountNumber());

            verify(accountRepository).countByCustomerName(request.getCustomerName());
        }

        @Test
        void createAccount_invalidAlias_throwsInvalidRequestException() {
            AccountRequest request = createValidRequest();
            request.setAccountAlias("somethinglength");

            assertThrows(InvalidRequestException.class, () -> accountService.createAccount(request));

            verify(accountRepository, never()).countByCustomerName(any());
            verify(accountRepository, never()).save(any());
        }

        @Test
        void createAccount_offensiveAlias_throwsOffensiveNickNameException() {
            AccountRequest request = createValidRequest();
            request.setAccountAlias("badword");

            assertThrows(OffensiveNickNameException.class, () -> accountService.createAccount(request));

            verify(accountRepository, never()).countByCustomerName(any());
            verify(accountRepository, never()).save(any());
        }

        @Test
        void createAccount_tooManyAccounts_throwsTooManyAccountsException() {
            AccountRequest request = createValidRequest();

            when(accountRepository.countByCustomerName(request.getCustomerName())).thenReturn(5L);

            TooManyAccountsException ex = assertThrows(TooManyAccountsException.class, () -> {
                accountService.createAccount(request);
            });

            assertEquals("Customer already has 5 accounts.", ex.getMessage());
            verify(accountRepository).countByCustomerName(request.getCustomerName());
            verify(accountRepository, never()).save(any());
        }

        @Test
        void createAccount_saveThrows_exceptionHandled() {
            AccountRequest request = createValidRequest();

            when(accountRepository.countByCustomerName(request.getCustomerName())).thenReturn(1L);
            when(accountRepository.save(any(Account.class))).thenThrow(new RuntimeException("DB error"));

            AccountCreationFailedException ex = assertThrows(AccountCreationFailedException.class, () -> {
                accountService.createAccount(request);
            });

            assertEquals("Failed to create Account", ex.getMessage());
        }

        @Test
        void createAccount_invalidRequest_throwsInvalidRequestException() {
            AccountRequest request = new AccountRequest(); // missing fields

            InvalidRequestException ex = assertThrows(InvalidRequestException.class, () -> {
                accountService.createAccount(request);
            });
            System.out.println(ex.getMessage());
            assertTrue(ex.getMessage().contains("Customer Name is empty, Account Alias is empty"));
            verify(accountRepository, never()).countByCustomerName(any());
            verify(accountRepository, never()).save(any());
        }
    }

    @Nested
    class GetAccountByCustomerNameTests {
        @Test
        void getAccountByCustomerName_success() {
            String customerName = "Alice";
            Account account1 = createAccountEntity(1L, customerName, "Primary", "acc-001");
            Account account2 = createAccountEntity(2L, customerName, "Secondary", "acc-002");
            List<Account> accounts = List.of(account1, account2);

            when(accountRepository.findByCustomerName(customerName)).thenReturn(accounts);

            List<AccountResponse> responses = accountService.getAccountByCustomerName(customerName);

            assertEquals(2, responses.size());
            assertEquals(customerName, responses.get(0).getCustomerName());
            assertEquals("Primary", responses.get(0).getAccountAlias());
            assertEquals(customerName, responses.get(1).getCustomerName());
            assertEquals("Secondary", responses.get(1).getAccountAlias());

            verify(accountRepository).findByCustomerName(customerName);
        }

        @Test
        void getAccountByCustomerName_notFound_throwsAccountNotFoundException() {
            String customerName = "Unknown";

            when(accountRepository.findByCustomerName(customerName)).thenReturn(Collections.emptyList());

            AccountNotFoundException ex = assertThrows(AccountNotFoundException.class, () -> {
                accountService.getAccountByCustomerName(customerName);
            });

            assertTrue(ex.getMessage().contains("No account found for customer name"));
        }

    }

    @Nested
    class GetAccountByIdTests {
        @Test
        void getAccountById_success() {
            Long id = 10L;
            Account account = createAccountEntity(id, "Bob", "Alias", "acc-123");
            when(accountRepository.findById(id)).thenReturn(Optional.of(account));

            AccountResponse response = accountService.getAccountById(id);

            assertNotNull(response);
            assertEquals(id, response.getId());
            assertEquals("Bob", response.getCustomerName());
            verify(accountRepository).findById(id);
        }

        @Test
        void getAccountById_notFound_throwsAccountNotFoundException() {
            Long id = 999L;
            when(accountRepository.findById(id)).thenReturn(Optional.empty());

            AccountNotFoundException ex = assertThrows(AccountNotFoundException.class, () -> {
                accountService.getAccountById(id);
            });

            assertTrue(ex.getMessage().contains("No account for id"));
        }


        // Get Account by Account Number
        @Test
        void getAccountByNumber_success() {
            String accNum = "acc-789";
            Account account = createAccountEntity(5L, "Charlie", "Alias", accNum);
            when(accountRepository.findByAccountNumber(accNum)).thenReturn(Optional.of(account));

            AccountResponse response = accountService.getAccountByNumber(accNum);

            assertNotNull(response);
            assertEquals(accNum, response.getAccountNumber());
            verify(accountRepository).findByAccountNumber(accNum);
        }

        @Test
        void getAccountByNumber_notFound_throwsAccountNotFoundException() {
            String accNum = "unknown-acc";
            when(accountRepository.findByAccountNumber(accNum)).thenReturn(Optional.empty());

            AccountNotFoundException ex = assertThrows(AccountNotFoundException.class, () -> {
                accountService.getAccountByNumber(accNum);
            });

            assertTrue(ex.getMessage().contains("No account for number"));
        }
    }


}
