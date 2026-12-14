package com.sgms.savings;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SavingsPaymentRepository extends JpaRepository<SavingsPayment, Long> {
    Optional<SavingsPayment> findBySlotIdAndContributionMonth(Long slotId, LocalDate contributionMonth);
    List<SavingsPayment> findByMemberIdOrderByContributionMonthDesc(Long memberId);
    List<SavingsPayment> findByStatusOrderByCreatedAtDesc(String status);
    List<SavingsPayment> findByContributionMonthOrderByMemberIdAsc(LocalDate month);
    boolean existsByReference(String reference);

    @Query("SELECT COALESCE(SUM(s.paidAmount),0) FROM SavingsPayment s WHERE s.status = 'VERIFIED' OR s.status = 'PARTIALLY_PAID'")
    BigDecimal totalVerifiedSavings();

    @Query("SELECT COALESCE(SUM(s.expectedAmount),0) FROM SavingsPayment s WHERE s.contributionMonth = :month")
    BigDecimal expectedForMonth(LocalDate month);

    @Query("SELECT COALESCE(SUM(s.paidAmount),0) FROM SavingsPayment s WHERE s.contributionMonth = :month AND (s.status = 'VERIFIED' OR s.status = 'PARTIALLY_PAID')")
    BigDecimal verifiedForMonth(LocalDate month);

    @Query("SELECT COALESCE(SUM(s.paidAmount),0) FROM SavingsPayment s WHERE s.member.id = :memberId AND (s.status = 'VERIFIED' OR s.status = 'PARTIALLY_PAID')")
    BigDecimal totalVerifiedForMember(Long memberId);
}
