package com.example.loan.enums;

public enum LoanStatus {
    AUTO_APPROVED("The monthly EMI is 40% of monthly income or less."),
    MANUAL_REVIEW("The monthly EMI exceeds 40% of monthly income and is at most 50%."),
    AUTO_REJECTED("The monthly EMI exceeds 50% of monthly income.");

    private final String reason;

    LoanStatus(String reason) {
        this.reason = reason;
    }

    public String reason() {
        return reason;
    }
}
