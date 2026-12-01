package com.example.loan.dto;

import com.example.loan.enums.LoanStatus;
import java.math.BigDecimal;
import java.time.Instant;

public record LoanResponse(
        Long id, String applicantName, String email, BigDecimal loanAmount,
        BigDecimal monthlyIncome, Integer tenureMonths, BigDecimal annualInterestRate,
        BigDecimal monthlyEmi, BigDecimal dtiPercentage, BigDecimal totalPayable,
        BigDecimal totalInterest, LoanStatus status, String reason, Instant submittedAt
) {}
