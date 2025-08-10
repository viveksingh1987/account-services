package com.bank.account.exception;

public class InvalidRequestException extends RuntimeException{

    public InvalidRequestException(String message, String errors) {
        super(message + errors);
    }
}
