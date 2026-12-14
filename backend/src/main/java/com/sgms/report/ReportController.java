package com.sgms.report;

import com.sgms.common.ApiResponse;
import com.sgms.finance.FinancialTransactionRepository;
import com.sgms.loan.LoanRepository;
import com.sgms.member.MemberRepository;
import com.sgms.member.MemberSlotRepository;
import com.sgms.savings.SavingsPaymentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final MemberRepository memberRepository;
    private final MemberSlotRepository slotRepository;
    private final SavingsPaymentRepository savingsRepo;
    private final LoanRepository loanRepository;
    private final FinancialTransactionRepository txRepo;

    public ReportController(MemberRepository memberRepository, MemberSlotRepository slotRepository,
                            SavingsPaymentRepository savingsRepo, LoanRepository loanRepository,
                            FinancialTransactionRepository txRepo) {
        this.memberRepository = memberRepository;
        this.slotRepository = slotRepository;
        this.savingsRepo = savingsRepo;
        this.loanRepository = loanRepository;
        this.txRepo = txRepo;
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','CHAIRPERSON','TREASURER','SECRETARY')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> dashboard() {
        LocalDate month = LocalDate.now().withDayOfMonth(1);
        Map<String, Object> d = new HashMap<>();
        d.put("totalMembers", memberRepository.count());
        d.put("totalSlots", slotRepository.count());
        d.put("expectedSavingsThisMonth", n(savingsRepo.expectedForMonth(month)));
        d.put("verifiedSavingsThisMonth", n(savingsRepo.verifiedForMonth(month)));
        d.put("totalVerifiedSavings", n(savingsRepo.totalVerifiedSavings()));
        d.put("outstandingLoanPrincipal", n(loanRepository.totalOutstandingPrincipal()));
        d.put("outstandingLoanInterest", n(loanRepository.totalOutstandingInterest()));
        d.put("groupCashBalance", n(txRepo.netBalance()));
        d.put("pendingSavingsVerifications", savingsRepo.findByStatusOrderByCreatedAtDesc("PENDING_VERIFICATION").size());
        d.put("pendingLoans", loanRepository.findByStatusOrderByCreatedAtDesc("SUBMITTED").size());
        return ResponseEntity.ok(ApiResponse.ok(d));
    }

    @GetMapping("/member-summary")
    @PreAuthorize("hasRole('MEMBER')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> memberSummary(org.springframework.security.core.Authentication auth) {
        // resolved in frontend via /members/me + /savings/my + /loans/my; keep endpoint for convenience
        Map<String, Object> d = new HashMap<>();
        d.put("message", "Use /api/members/me, /api/savings/my, /api/loans/my for member dashboard data");
        return ResponseEntity.ok(ApiResponse.ok(d));
    }

    private BigDecimal n(BigDecimal v) { return v == null ? BigDecimal.ZERO : v; }
}
