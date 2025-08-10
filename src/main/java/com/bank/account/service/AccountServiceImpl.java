package com.bank.account.service;

import com.bank.account.dto.AccountRequest;
import com.bank.account.dto.AccountResponse;
import com.bank.account.exception.*;
import com.bank.account.model.Account;
import com.bank.account.repository.AccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class AccountServiceImpl implements  AccountService {

    private static final Logger logger = LoggerFactory.getLogger(AccountServiceImpl.class);

    private static final List<String> OFFENSIVE_WORDS = List.of("badword", "offensive");

    private final AccountRepository accountRepository;

    public AccountServiceImpl(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    /**
     * Creates a new account after validating request and business rules.
     * @param request Account request
     * @return Account details
     */
    @Override
    public AccountResponse createAccount(AccountRequest request) {

    validateRequest(request);
    validateOffensiveName(request.getAccountAlias());

    long existingAccounts = accountRepository.countByCustomerName(request.getCustomerName());
    if (existingAccounts >= 5) {
        throw new TooManyAccountsException("Customer already has 5 accounts.");
    }

        Account account = Account.builder()
                .customerName(request.getCustomerName())
                .accountAlias(request.getAccountAlias())
                .accountNumber(UUID.randomUUID().toString())
                .build();

        try {
          Account savedAccount = accountRepository.save(account);

          logger.info("Account created successfully for customer: {}", request.getCustomerName());
          return mapToResponse(savedAccount);
        } catch (Exception ex) {
            logger.error("Error creating account for customer: {} | exception:{}", request.getCustomerName(), ex.getMessage());
            throw new AccountCreationFailedException("Failed to create Account");
        }
    }


    /**
     * Retrieves account by Customer name
     * @param customerName Customer name
     * @return List of accounts
     */
    @Override
    public List<AccountResponse> getAccountByCustomerName(String customerName) {

        List<Account> response =  accountRepository.findByCustomerName(customerName);
        if(response.isEmpty()){
            throw new AccountNotFoundException("No account found for customer name:" + customerName);
        }

        logger.info("Found {} account for customer: {}", response.size(),customerName);
        return response.stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Retrieves account by AccountID
     * @param id Account id
     * @return Account details
     */
    @Override
    public AccountResponse getAccountById(Long id) {
        return accountRepository.findById(id)
                .map(this::mapToResponse)
                .orElseThrow(()->new AccountNotFoundException("No account for id:" + id));
    }

    /**
     * Retrieves account by Account number
     * @param accountNumber Account number
     * @return Account details
     */
    @Override
    public AccountResponse getAccountByNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .map(this::mapToResponse)
                .orElseThrow(()->new AccountNotFoundException("No account for number:" + accountNumber));
    }


    /**
     *  Method validate name does not have offensive word
     * @param name Account alias
     */
    private void validateOffensiveName(String name) {
        if(name == null) return;
        for ( String word : OFFENSIVE_WORDS) {
            if (name.toLowerCase().contains(word)) {
                throw new OffensiveNickNameException("Invalid Account nick name.");
            }
        }
    }

    private void validateRequest(AccountRequest request) {

        List<String> errors = new ArrayList<>();

        if ( isNullOrEmpty(request.getCustomerName())){
            errors.add("Customer Name is empty");
        }

        if ( isNullOrEmpty(request.getAccountAlias())){
            errors.add("Account Alias is empty");
        } else {
            int length = request.getAccountAlias().length();
            if(length <5 || length >10) {
                errors.add("Account Alias length must be between 5 and 10 characters");
            }
        }

        if(!errors.isEmpty()){
            throw new InvalidRequestException("Bad inputs. ", String.join(", ", errors));
        }
    }

    private boolean isNullOrEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    /**
     * Maps Account entity to Account Response
     * @param account Account object
     * @return Account response
     */
    private AccountResponse mapToResponse(Account account) {
        return AccountResponse.builder()
                .id(account.getId())
                .accountNumber(account.getAccountNumber())
                .accountAlias(account.getAccountAlias())
                .customerName(account.getCustomerName())
                .build();
    }
}
