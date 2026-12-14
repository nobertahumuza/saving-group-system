package com.sgms.finance;

import com.sgms.common.BadRequestException;
import com.sgms.common.ResourceNotFoundException;
import com.sgms.loan.Loan;
import com.sgms.loan.LoanRepository;
import com.sgms.member.Member;
import com.sgms.member.MemberRepository;
import com.sgms.savings.SavingsPaymentRepository;
import com.sgms.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
public class ExitFineService {
    private final FineRepository fineRepository;
    private final ExitRequestRepository exitRequestRepository;
    private final MemberRepository memberRepository;
    private final SavingsPaymentRepository savingsPaymentRepository;
    private final LoanRepository loanRepository;
    private final SystemSettingService settings;
    private final FinancialTransactionService txService;

    public ExitFineService(FineRepository fineRepository, ExitRequestRepository exitRequestRepository,
                           MemberRepository memberRepository, SavingsPaymentRepository savingsPaymentRepository,
                           LoanRepository loanRepository, SystemSettingService settings,
                           FinancialTransactionService txService) {
        this.fineRepository = fineRepository;
        this.exitRequestRepository = exitRequestRepository;
        this.memberRepository = memberRepository;
        this.savingsPaymentRepository = savingsPaymentRepository;
        this.loanRepository = loanRepository;
        this.settings = settings;
        this.txService = txService;
    }

    @Transactional
    public Fine createFine(Long memberId, String type, BigDecimal amount, String reason, User issuer) {
        Member member = memberRepository.findById(memberId).orElseThrow(() -> new ResourceNotFoundException("Member not found"));
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) throw new BadRequestException("Fine amount must be positive");
        Fine fine = new Fine();
        fine.setMember(member);
        fine.setFineType(type == null ? "OTHER" : type);
        fine.setAmount(amount);
        fine.setReason(reason);
        fine.setStatus("PENDING");
        fine.setIssuedBy(issuer);
        return fineRepository.save(fine);
    }

    @Transactional
    public Fine payFine(Long fineId, User recorder) {
        Fine fine = fineRepository.findById(fineId).orElseThrow(() -> new ResourceNotFoundException("Fine not found"));
        if ("PAID".equals(fine.getStatus())) throw new BadRequestException("Fine already paid");
        fine.setStatus("PAID");
        fine.setPaidAt(Instant.now());
        fineRepository.save(fine);
        txService.record("FINE_PAYMENT", "IN", fine.getAmount(), fine.getMember(), "FINE", fine.getId(),
                "Fine payment: " + fine.getFineType(), recorder);
        return fine;
    }

    @Transactional(readOnly = true)
    public List<Fine> listFines() { return fineRepository.findAll(); }
    @Transactional(readOnly = true)
    public List<Fine> listFinesForMember(Long memberId) { return fineRepository.findByMemberIdOrderByIssuedAtDesc(memberId); }

    @Transactional
    public ExitRequest requestExit(Long memberId, String reason) {
        Member member = memberRepository.findById(memberId).orElseThrow(() -> new ResourceNotFoundException("Member not found"));
        if ("EXITED".equals(member.getStatus())) throw new BadRequestException("Member has already exited");
        ExitRequest req = new ExitRequest();
        req.setMember(member);
        req.setReason(reason);
        req.setStatus("PENDING");

        BigDecimal totalSavings = n(savingsPaymentRepository.totalVerifiedForMember(memberId));
        BigDecimal outstandingPrincipal = BigDecimal.ZERO;
        BigDecimal outstandingInterest = BigDecimal.ZERO;
        for (Loan loan : loanRepository.findByMemberIdOrderByCreatedAtDesc(memberId)) {
            if ("DISBURSED".equals(loan.getStatus()) || "APPROVED".equals(loan.getStatus())) {
                outstandingPrincipal = outstandingPrincipal.add(n(loan.getOutstandingPrincipal()));
                outstandingInterest = outstandingInterest.add(n(loan.getOutstandingInterest()));
            }
        }
        BigDecimal unpaidObligations = outstandingPrincipal.add(outstandingInterest);
        // include pending fines
        BigDecimal pendingFines = fineRepository.findByMemberIdOrderByIssuedAtDesc(memberId).stream()
                .filter(f -> "PENDING".equals(f.getStatus()))
                .map(Fine::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        unpaidObligations = unpaidObligations.add(pendingFines);

        BigDecimal exitFine = settings.getDecimal("EXIT_FINE_DEFAULT", "20000");
        BigDecimal net = totalSavings.subtract(outstandingPrincipal).subtract(outstandingInterest).subtract(pendingFines).subtract(exitFine);

        req.setTotalSavings(totalSavings);
        req.setOutstandingLoanPrincipal(outstandingPrincipal);
        req.setOutstandingInterest(outstandingInterest);
        req.setUnpaidObligations(unpaidObligations);
        req.setExitFine(exitFine);
        req.setNetSettlement(net);
        ExitRequest saved = exitRequestRepository.save(req);
        member.setStatus("EXIT_PENDING");
        memberRepository.save(member);
        return saved;
    }

    @Transactional
    public ExitRequest reviewExit(Long requestId, User reviewer, boolean approve, String note) {
        ExitRequest req = exitRequestRepository.findById(requestId).orElseThrow(() -> new ResourceNotFoundException("Exit request not found"));
        if (!"PENDING".equals(req.getStatus())) throw new BadRequestException("Exit request is not pending");
        req.setReviewedBy(reviewer);
        req.setReviewedAt(Instant.now());
        req.setReviewNote(note);
        if (approve) {
            req.setStatus("APPROVED");
            // Do not mark exited/settled automatically until treasurer settles; but for simplicity mark exited.
            Member member = req.getMember();
            member.setStatus("EXITED");
            memberRepository.save(member);
            // Record exit fine as a fine/payment entry? We'll create a fine record for audit.
            Fine fine = new Fine();
            fine.setMember(member);
            fine.setFineType("EXIT_FINE");
            fine.setAmount(req.getExitFine());
            fine.setReason("Exit fine for approved exit request #" + req.getId());
            fine.setStatus("PENDING");
            fine.setIssuedBy(reviewer);
            fineRepository.save(fine);
        } else {
            req.setStatus("REJECTED");
            Member member = req.getMember();
            member.setStatus("ACTIVE");
            memberRepository.save(member);
        }
        return exitRequestRepository.save(req);
    }

    @Transactional(readOnly = true)
    public List<ExitRequest> listExitRequests() { return exitRequestRepository.findAll(); }
    @Transactional(readOnly = true)
    public List<ExitRequest> listExitRequestsForMember(Long memberId) { return exitRequestRepository.findByMemberIdOrderByCreatedAtDesc(memberId); }

    private BigDecimal n(BigDecimal v) { return v == null ? BigDecimal.ZERO : v; }
}
