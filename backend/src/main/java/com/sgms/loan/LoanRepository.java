package com.sgms.loan;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.math.BigDecimal;
import java.util.List;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    List<Loan> findByMemberIdOrderByCreatedAtDesc(Long memberId);
    List<Loan> findByStatusOrderByCreatedAtDesc(String status);

    @Query("SELECT COALESCE(SUM(l.outstandingPrincipal),0) FROM Loan l WHERE l.status IN ('DISBURSED','APPROVED')")
    BigDecimal totalOutstandingPrincipal();

    @Query("SELECT COALESCE(SUM(l.outstandingInterest),0) FROM Loan l WHERE l.status IN ('DISBURSED','APPROVED')")
    BigDecimal totalOutstandingInterest();
}
