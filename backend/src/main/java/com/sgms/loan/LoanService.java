package com.sgms.loan;

import com.sgms.common.BadRequestException;
import com.sgms.common.ResourceNotFoundException;
import com.sgms.finance.FinancialTransactionService;
import com.sgms.finance.SystemSettingService;
import com.sgms.member.Member;
import com.sgms.member.MemberRepository;
import com.sgms.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class LoanService {
    private final LoanRepository loanRepository;
    private final LoanRepaymentRepository repaymentRepository;
    private final MemberRepository memberRepository;
    private final FinancialTransactionService txService;
    private final SystemSettingService settings;

    public LoanService(LoanRepository loanRepository, LoanRepaymentRepository repaymentRepository,
                       MemberRepository memberRepository, FinancialTransactionService txService,
                       SystemSettingService settings) {
        this.loanRepository = loanRepository;
        this.repaymentRepository = repaymentRepository;
        this.memberRepository = memberRepository;
        this.txService = txService;
        this.settings = settings;
    }

    @Transactional
    public Loan apply(Long memberId, LoanApplyRequest req) {
        Member member = memberRepository.findById(memberId).orElseThrow(() -> new ResourceNotFoundException("Member not found"));
        if (!"ACTIVE".equals(member.getStatus())) throw new BadRequestException("Only active members can apply for loans");
        if (req.getPrincipalAmount() == null || req.getPrincipalAmount().compareTo(new BigDecimal("1000")) < 0) {
            throw new BadRequestException("Loan amount is too small");
        }
        BigDecimal rate = settings.getDecimal("LOAN_INTEREST_RATE_MONTHLY", "0.10");
        Loan loan = new Loan();
        loan.setMember(member);
        loan.setLoanNumber(nextLoanNumber());
        loan.setPrincipalAmount(req.getPrincipalAmount().setScale(2, RoundingMode.HALF_UP));
        loan.setInterestRateMonthly(rate);
        loan.setPurpose(req.getPurpose());
        loan.setRepaymentPeriodMonths(req.getRepaymentPeriodMonths());
        loan.setGuarantorNames(req.getGuarantorNames());
        loan.setStatus("SUBMITTED");
        // Simple interest: principal * rate * months
        BigDecimal totalInterest = loan.getPrincipalAmount().multiply(rate).multiply(BigDecimal.valueOf(req.getRepaymentPeriodMonths())).setScale(2, RoundingMode.HALF_UP);
        loan.setTotalInterestExpected(totalInterest);
        loan.setTotalPayable(loan.getPrincipalAmount().add(totalInterest));
        loan.setOutstandingPrincipal(loan.getPrincipalAmount());
        loan.setOutstandingInterest(totalInterest);
        return loanRepository.save(loan);
    }

    @Transactional
    public Loan review(Long loanId, User reviewer, String action, String note) {
        Loan loan = get(loanId);
        switch (action.toUpperCase()) {
            case "UNDER_REVIEW" -> {
                if (!"SUBMITTED".equals(loan.getStatus())) throw new BadRequestException("Loan cannot be moved to under review");
                loan.setStatus("UNDER_REVIEW");
            }
            case "APPROVE" -> {
                if (!("SUBMITTED".equals(loan.getStatus()) || "UNDER_REVIEW".equals(loan.getStatus())))
                    throw new BadRequestException("Loan cannot be approved in its current state");
                loan.setStatus("APPROVED");
                loan.setApprovedBy(reviewer);
                loan.setApprovedAt(Instant.now());
            }
            case "REJECT" -> {
                if (!("SUBMITTED".equals(loan.getStatus()) || "UNDER_REVIEW".equals(loan.getStatus())))
                    throw new BadRequestException("Loan cannot be rejected in its current state");
                loan.setStatus("REJECTED");
                loan.setApprovedBy(reviewer);
                loan.setApprovedAt(Instant.now());
            }
            default -> throw new BadRequestException("Unknown action: " + action);
        }
        return loanRepository.save(loan);
    }

    @Transactional
    public Loan disburse(Long loanId, User treasurer) {
        Loan loan = get(loanId);
        if (!"APPROVED".equals(loan.getStatus())) throw new BadRequestException("Only approved loans can be disbursed");
        loan.setStatus("DISBURSED");
        loan.setDisbursedBy(treasurer);
        loan.setDisbursedAt(Instant.now());
        loan.setDueDate(LocalDate.now().plusMonths(loan.getRepaymentPeriodMonths()));
        loanRepository.save(loan);
        txService.record("LOAN_DISBURSEMENT", "OUT", loan.getPrincipalAmount(), loan.getMember(),
                "LOAN", loan.getId(), "Loan disbursement " + loan.getLoanNumber(), treasurer);
        return loan;
    }

    @Transactional
    public LoanRepayment repay(Long loanId, LoanRepaymentRequest req, User recorder) {
        Loan loan = get(loanId);
        if (!"DISBURSED".equals(loan.getStatus()) && !"APPROVED".equals(loan.getStatus())) {
            // allow repayment if disbursed; approved but not disbursed shouldn't happen
        }
        if (!"DISBURSED".equals(loan.getStatus())) throw new BadRequestException("Loan must be disbursed before repayment");
        if (req.getAmount() == null || req.getAmount().compareTo(BigDecimal.ZERO) <= 0) throw new BadRequestException("Amount must be positive");

        BigDecimal remaining = loan.getOutstandingPrincipal().add(loan.getOutstandingInterest());
        if (req.getAmount().compareTo(remaining) > 0) throw new BadRequestException("Repayment exceeds outstanding balance");

        // Apply to interest first, then principal (simple and transparent)
        BigDecimal interestComponent = req.getAmount().min(loan.getOutstandingInterest());
        BigDecimal principalComponent = req.getAmount().subtract(interestComponent);
        if (principalComponent.compareTo(loan.getOutstandingPrincipal()) > 0) {
            throw new BadRequestException("Repayment allocation exceeds outstanding principal");
        }

        LoanRepayment repayment = new LoanRepayment();
        repayment.setLoan(loan);
        repayment.setReceiptNumber(nextReceiptNumber());
        repayment.setPaymentDate(req.getPaymentDate() != null ? req.getPaymentDate() : LocalDate.now());
        repayment.setAmount(req.getAmount().setScale(2, RoundingMode.HALF_UP));
        repayment.setInterestComponent(interestComponent.setScale(2, RoundingMode.HALF_UP));
        repayment.setPrincipalComponent(principalComponent.setScale(2, RoundingMode.HALF_UP));
        repayment.setPaymentMethod(req.getPaymentMethod());
        repayment.setReference(req.getReference());
        repayment.setNotes(req.getNotes());
        repayment.setRecordedBy(recorder);
        repaymentRepository.save(repayment);

        loan.setOutstandingInterest(loan.getOutstandingInterest().subtract(interestComponent));
        loan.setOutstandingPrincipal(loan.getOutstandingPrincipal().subtract(principalComponent));
        if (loan.getOutstandingPrincipal().compareTo(BigDecimal.ZERO) <= 0 && loan.getOutstandingInterest().compareTo(BigDecimal.ZERO) <= 0) {
            loan.setOutstandingPrincipal(BigDecimal.ZERO);
            loan.setOutstandingInterest(BigDecimal.ZERO);
            loan.setStatus("COMPLETED");
        }
        loanRepository.save(loan);

        // Record financial transactions (split for clarity)
        if (interestComponent.compareTo(BigDecimal.ZERO) > 0) {
            txService.record("INTEREST_PAYMENT", "IN", interestComponent, loan.getMember(), "LOAN_REPAYMENT", repayment.getId(),
                    "Loan interest repayment " + loan.getLoanNumber(), recorder);
        }
        if (principalComponent.compareTo(BigDecimal.ZERO) > 0) {
            txService.record("LOAN_REPAYMENT", "IN", principalComponent, loan.getMember(), "LOAN_REPAYMENT", repayment.getId(),
                    "Loan principal repayment " + loan.getLoanNumber(), recorder);
        }
        return repayment;
    }

    @Transactional(readOnly = true)
    public Loan get(Long id) { return loanRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Loan not found")); }
    @Transactional(readOnly = true)
    public List<Loan> listAll() { return loanRepository.findAll(); }
    @Transactional(readOnly = true)
    public List<Loan> listByMember(Long memberId) { return loanRepository.findByMemberIdOrderByCreatedAtDesc(memberId); }
    @Transactional(readOnly = true)
    public List<LoanRepayment> repayments(Long loanId) { return repaymentRepository.findByLoanIdOrderByPaymentDateDesc(loanId); }

    private String nextLoanNumber() {
        return "LN-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }
    private String nextReceiptNumber() {
        return "RCPT-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
