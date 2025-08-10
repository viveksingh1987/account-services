package com.bank.account.controller;

import com.bank.account.dto.AccountRequest;
import com.bank.account.dto.AccountResponse;
import com.bank.account.service.AccountService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.util.List;

@RestController
@Slf4j
@RequestMapping("/api/account")
public class AccountController {

    private static final Logger logger = LoggerFactory.getLogger(AccountController.class);

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    // TODO: Add Swagger documentation
    // TODO: Add Redis caching

    /**
     * Creates new account
     */
    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(@Valid @RequestBody  AccountRequest request) {
        logger.info("Received request to create account for customer: {}", request.getCustomerName());

        AccountResponse account = accountService.createAccount(request);

        logger.info("Successfully created account for customer:{}", request.getCustomerName());
        return ResponseEntity.status(HttpStatus.CREATED).body(account);
    }

    /**
     * Retrieves by Account ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> searchAccountById(@PathVariable Long id) {
        logger.info("Searching for account with ID: {}", id);

        AccountResponse account = accountService.getAccountById(id);
        logger.info("Found Account for Id:{}, Response:{} ", id, account);
        return ResponseEntity.ok(account);
    }

    /**
     * Retrieves all accounts for a customer name.
     */
    @GetMapping("/customer")
    public ResponseEntity<List<AccountResponse>> searchAccountsByCustomerName(@RequestParam String customerName) {
        logger.info("Searching for accounts with customerName: {}", customerName);

        List<AccountResponse> accounts = accountService.getAccountByCustomerName(customerName);
        logger.info("Found {} accounts for customer: {}", accounts.size(), customerName);
        return ResponseEntity.ok(accounts);
    }
}
