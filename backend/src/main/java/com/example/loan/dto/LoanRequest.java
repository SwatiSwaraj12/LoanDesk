package com.example.loan.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record LoanRequest(
        @NotBlank @Size(max = 120) String applicantName,
        @NotBlank @Email @Size(max = 254) String email,
        @NotNull @Positive @Digits(integer = 12, fraction = 2) BigDecimal loanAmount,
        @NotNull @Positive @Digits(integer = 12, fraction = 2) BigDecimal monthlyIncome,
        @NotNull @Min(1) @Max(600) Integer tenureMonths,
        @NotNull @PositiveOrZero @Digits(integer = 4, fraction = 4) BigDecimal annualInterestRate
) {
    public LoanRequest {
        applicantName = applicantName == null ? null : applicantName.strip();
        email = email == null ? null : email.strip();
    }
}
