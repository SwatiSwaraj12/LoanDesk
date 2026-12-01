package com.example.loan.exception;

public class LoanNotFoundException extends RuntimeException {
    public LoanNotFoundException(long id) {
        super("Application " + id + " was not found.");
    }
}
