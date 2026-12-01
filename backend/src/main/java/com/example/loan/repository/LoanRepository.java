package com.example.loan.repository;

import com.example.loan.entity.LoanApplication;
import com.example.loan.enums.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface LoanRepository extends JpaRepository<LoanApplication, Long> {
    List<LoanApplication> findAllByOrderBySubmittedAtDescIdDesc();

    List<LoanApplication> findByStatusOrderBySubmittedAtDescIdDesc(LoanStatus status);

    @Query("select loan.status as status, count(loan) as total from LoanApplication loan group by loan.status")
    List<StatusCount> countByStatus();

    interface StatusCount {
        LoanStatus getStatus();
        long getTotal();
    }
}
