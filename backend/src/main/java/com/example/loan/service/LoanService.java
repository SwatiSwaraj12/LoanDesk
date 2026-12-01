package com.example.loan.service;

import com.example.loan.dto.LoanRequest;
import com.example.loan.dto.LoanResponse;
import com.example.loan.dto.LoanStats;
import com.example.loan.entity.LoanApplication;
import com.example.loan.enums.LoanStatus;
import com.example.loan.exception.LoanNotFoundException;
import com.example.loan.repository.LoanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LoanService {
    private final LoanRepository repository;

    @Transactional
    public LoanResponse submit(LoanRequest request) {
        var result = LoanCalculator.evaluate(request.loanAmount(), request.monthlyIncome(),
                request.tenureMonths(), request.annualInterestRate());
        var application = new LoanApplication(request, result.monthlyEmi(), result.dtiPercentage(),
                result.totalPayable(), result.totalInterest(), result.status());
        return toResponse(repository.save(application));
    }

    public List<LoanResponse> list(LoanStatus status) {
        var applications = status == null
                ? repository.findAllByOrderBySubmittedAtDescIdDesc()
                : repository.findByStatusOrderBySubmittedAtDescIdDesc(status);
        return applications.stream().map(this::toResponse).toList();
    }

    public LoanResponse get(long id) {
        return repository.findById(id).map(this::toResponse)
                .orElseThrow(() -> new LoanNotFoundException(id));
    }

    public LoanStats stats() {
        var counts = new EnumMap<LoanStatus, Long>(LoanStatus.class);
        repository.countByStatus().forEach(row -> counts.put(row.getStatus(), row.getTotal()));
        long approved = counts.getOrDefault(LoanStatus.AUTO_APPROVED, 0L);
        long review = counts.getOrDefault(LoanStatus.MANUAL_REVIEW, 0L);
        long rejected = counts.getOrDefault(LoanStatus.AUTO_REJECTED, 0L);
        return new LoanStats(approved + review + rejected, approved, review, rejected);
    }

    private LoanResponse toResponse(LoanApplication loan) {
        return new LoanResponse(loan.getId(), loan.getApplicantName(), loan.getEmail(), loan.getLoanAmount(),
                loan.getMonthlyIncome(), loan.getTenureMonths(), loan.getAnnualInterestRate(), loan.getMonthlyEmi(),
                loan.getDtiPercentage(), loan.getTotalPayable(), loan.getTotalInterest(), loan.getStatus(),
                loan.getStatus().reason(), loan.getSubmittedAt());
    }
}
