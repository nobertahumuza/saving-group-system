package com.sgms.finance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.math.BigDecimal;
import java.util.List;

public interface FinancialTransactionRepository extends JpaRepository<FinancialTransaction, Long> {
    List<FinancialTransaction> findTop200ByOrderByCreatedAtDesc();
    List<FinancialTransaction> findByMemberIdOrderByCreatedAtDesc(Long memberId);

    @Query("SELECT COALESCE(SUM(CASE WHEN t.direction='IN' THEN t.amount ELSE -t.amount END), 0) FROM FinancialTransaction t")
    BigDecimal netBalance();
}
