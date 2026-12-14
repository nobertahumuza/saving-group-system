package com.sgms.loan;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LoanRepaymentRepository extends JpaRepository<LoanRepayment, Long> {
    List<LoanRepayment> findByLoanIdOrderByPaymentDateDesc(Long loanId);
}
