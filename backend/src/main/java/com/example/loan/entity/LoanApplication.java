package com.example.loan.entity;

import com.example.loan.dto.LoanRequest;
import com.example.loan.enums.LoanStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "loan_applications")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LoanApplication {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String applicantName;

    @Column(nullable = false, length = 254)
    private String email;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal loanAmount;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal monthlyIncome;

    @Column(nullable = false)
    private Integer tenureMonths;

    @Column(nullable = false, precision = 8, scale = 4)
    private BigDecimal annualInterestRate;

    @Column(nullable = false, precision = 22, scale = 2)
    private BigDecimal monthlyEmi;

    @Column(nullable = false, precision = 22, scale = 2)
    private BigDecimal dtiPercentage;

    @Column(nullable = false, precision = 22, scale = 2)
    private BigDecimal totalPayable;

    @Column(nullable = false, precision = 22, scale = 2)
    private BigDecimal totalInterest;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LoanStatus status;

    @Column(nullable = false, updatable = false)
    private Instant submittedAt;

    public LoanApplication(LoanRequest request, BigDecimal monthlyEmi, BigDecimal dtiPercentage,
                           BigDecimal totalPayable, BigDecimal totalInterest, LoanStatus status) {
        applicantName = request.applicantName();
        email = request.email();
        loanAmount = request.loanAmount();
        monthlyIncome = request.monthlyIncome();
        tenureMonths = request.tenureMonths();
        annualInterestRate = request.annualInterestRate();
        this.monthlyEmi = monthlyEmi;
        this.dtiPercentage = dtiPercentage;
        this.totalPayable = totalPayable;
        this.totalInterest = totalInterest;
        this.status = status;
        submittedAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
    }
}
