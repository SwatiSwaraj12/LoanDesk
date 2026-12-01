package com.example.loan.service;

import com.example.loan.enums.LoanStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class LoanCalculatorTest {
    @ParameterizedTest
    @CsvSource({
            "39999.99, AUTO_APPROVED, 40.00",
            "40000, AUTO_APPROVED, 40.00",
            "40000.01, MANUAL_REVIEW, 40.00",
            "50000, MANUAL_REVIEW, 50.00",
            "50000.01, AUTO_REJECTED, 50.00"
    })
    void comparesExactDtiEvenWhenDisplayRoundsToTheBoundary(
            String principal, LoanStatus expected, String displayedDti) {
        var result = LoanCalculator.evaluate(new BigDecimal(principal), new BigDecimal("10000"),
                10, BigDecimal.ZERO);
        assertThat(result.status()).isEqualTo(expected);
        assertThat(result.dtiPercentage()).isEqualByComparingTo(displayedDti);
    }

    @ParameterizedTest
    @CsvSource({
            "40000, AUTO_APPROVED",
            "40000.01, MANUAL_REVIEW",
            "50000, MANUAL_REVIEW",
            "50000.01, AUTO_REJECTED"
    })
    void comparesExactDtiWithPositiveInterest(String principal, LoanStatus expected) {
        var result = LoanCalculator.evaluate(new BigDecimal(principal), new BigDecimal("101000"),
                1, new BigDecimal("12"));
        assertThat(result.status()).isEqualTo(expected);
    }

    @Test
    void amortizesPrincipalWithReducingBalanceInterest() {
        var result = LoanCalculator.evaluate(new BigDecimal("100000"), new BigDecimal("50000"),
                12, new BigDecimal("12"));
        assertThat(result.monthlyEmi()).isEqualByComparingTo("8884.88");
        assertThat(result.dtiPercentage()).isEqualByComparingTo("17.77");
        assertThat(result.totalPayable()).isEqualByComparingTo("106618.55");
        assertThat(result.totalInterest()).isEqualByComparingTo("6618.55");
    }

    @Test
    void dividesPrincipalByTermForZeroInterest() {
        var result = LoanCalculator.evaluate(new BigDecimal("100"), new BigDecimal("100"),
                3, BigDecimal.ZERO);
        assertThat(result.monthlyEmi()).isEqualByComparingTo("33.33");
        assertThat(result.totalPayable()).isEqualByComparingTo("100.00");
        assertThat(result.totalInterest()).isEqualByComparingTo("0.00");
    }
}
