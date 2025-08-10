package com.bank.account.exception;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class AccountNotFoundException extends  RuntimeException {

    public AccountNotFoundException(String message) {
        super(message);
    }
}
