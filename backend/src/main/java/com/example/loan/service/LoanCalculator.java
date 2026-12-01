package com.example.loan.service;

import com.example.loan.enums.LoanStatus;

import java.math.BigDecimal;
import java.math.RoundingMode;

final class LoanCalculator {
    private static final BigDecimal MONTHLY_RATE_DIVISOR = BigDecimal.valueOf(1200);
    private static final BigDecimal APPROVAL_LIMIT = BigDecimal.valueOf(40);
    private static final BigDecimal REVIEW_LIMIT = BigDecimal.valueOf(50);

    private LoanCalculator() {}

    static Evaluation evaluate(BigDecimal principal, BigDecimal income, int months, BigDecimal annualRate) {
        BigDecimal emiNumerator = principal;
        BigDecimal emiDenominator = BigDecimal.valueOf(months);

        if (annualRate.signum() > 0) {
            // Multiply out the rate denominators to express EMI as an exact fraction.
            BigDecimal growth = MONTHLY_RATE_DIVISOR.add(annualRate).pow(months);
            BigDecimal base = MONTHLY_RATE_DIVISOR.pow(months);
            emiNumerator = principal.multiply(annualRate).multiply(growth);
            emiDenominator = MONTHLY_RATE_DIVISOR.multiply(growth.subtract(base));
        }

        BigDecimal dtiNumerator = emiNumerator.movePointRight(2);
        BigDecimal dtiDenominator = emiDenominator.multiply(income);

        // Compare the fractions before rounding, including exactly 40% and 50%.
        LoanStatus status;
        if (dtiNumerator.compareTo(dtiDenominator.multiply(APPROVAL_LIMIT)) <= 0) {
            status = LoanStatus.AUTO_APPROVED;
        } else if (dtiNumerator.compareTo(dtiDenominator.multiply(REVIEW_LIMIT)) <= 0) {
            status = LoanStatus.MANUAL_REVIEW;
        } else {
            status = LoanStatus.AUTO_REJECTED;
        }

        BigDecimal total = displayValue(emiNumerator.multiply(BigDecimal.valueOf(months)), emiDenominator);
        return new Evaluation(displayValue(emiNumerator, emiDenominator),
                displayValue(dtiNumerator, dtiDenominator), total, total.subtract(principal), status);
    }

    private static BigDecimal displayValue(BigDecimal numerator, BigDecimal denominator) {
        return numerator.divide(denominator, 2, RoundingMode.HALF_UP);
    }

    record Evaluation(BigDecimal monthlyEmi, BigDecimal dtiPercentage, BigDecimal totalPayable,
                      BigDecimal totalInterest, LoanStatus status) {}
}
