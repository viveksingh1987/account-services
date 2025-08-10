package com.bank.account.exception;

public class TooManyAccountsException extends  RuntimeException {
    public TooManyAccountsException(String message) {
        super(message);
    }
}
