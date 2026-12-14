package com.sgms.savings;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PaymentProofRepository extends JpaRepository<PaymentProof, Long> {
    List<PaymentProof> findBySavingsPaymentId(Long savingsPaymentId);
}
