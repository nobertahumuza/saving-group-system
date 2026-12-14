package com.sgms.savings;

import com.sgms.common.BadRequestException;
import com.sgms.common.ResourceNotFoundException;
import com.sgms.finance.FinancialTransactionService;
import com.sgms.finance.SystemSettingService;
import com.sgms.member.Member;
import com.sgms.member.MemberSlot;
import com.sgms.member.MemberSlotRepository;
import com.sgms.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class SavingsService {
    private final SavingsPaymentRepository savingsRepo;
    private final MemberSlotRepository slotRepo;
    private final FinancialTransactionService txService;
    private final SystemSettingService settings;

    public SavingsService(SavingsPaymentRepository savingsRepo,
                          MemberSlotRepository slotRepo,
                          FinancialTransactionService txService,
                          SystemSettingService settings) {
        this.savingsRepo = savingsRepo;
        this.slotRepo = slotRepo;
        this.txService = txService;
        this.settings = settings;
    }

    @Transactional
    public SavingsPayment submitPayment(SavingsSubmitRequest req, User submitter, Member actingMember, boolean enforceWindow) {
        MemberSlot slot = slotRepo.findById(req.getSlotId())
                .orElseThrow(() -> new ResourceNotFoundException("Slot not found"));
        Member member = slot.getMember();
        if (actingMember != null && !member.getId().equals(actingMember.getId())) {
            throw new BadRequestException("You can only submit payments for your own slots");
        }
        if (!slot.isActive()) throw new BadRequestException("Slot is not active");
        if (req.getPaidAmount() == null || req.getPaidAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Paid amount must be greater than zero");
        }

        LocalDate today = LocalDate.now();
        int openDay = settings.getInt("SAVINGS_OPEN_DAY", 15);
        int closeDay = settings.getInt("SAVINGS_CLOSE_DAY", 18);
        if (enforceWindow && (today.getDayOfMonth() < openDay || today.getDayOfMonth() > closeDay)) {
            throw new BadRequestException("Savings submissions are only allowed from day " + openDay + " to day " + closeDay + " of the month.");
        }

        LocalDate month = req.getContributionMonth().withDayOfMonth(1);
        SavingsPayment payment = savingsRepo.findBySlotIdAndContributionMonth(slot.getId(), month).orElse(null);
        if (payment != null) {
            if ("VERIFIED".equals(payment.getStatus()) || "PARTIALLY_PAID".equals(payment.getStatus())) {
                throw new BadRequestException("This slot already has a verified payment for the selected month");
            }
            if ("PENDING_VERIFICATION".equals(payment.getStatus())) {
                throw new BadRequestException("A payment for this slot/month is already pending verification");
            }
            // REJECTED or UNPAID -> allow resubmission by updating record
        } else {
            payment = new SavingsPayment();
            payment.setMember(member);
            payment.setSlot(slot);
            payment.setContributionMonth(month);
            payment.setExpectedAmount(slot.getMonthlyAmount());
            payment.setReference(generateReference(member.getMembershipNumber(), month, slot.getSlotNumber()));
        }
        payment.setPaidAmount(req.getPaidAmount().setScale(2));
        payment.setPaymentMethod(req.getPaymentMethod());
        payment.setNotes(req.getNotes());
        payment.setSubmittedBy(submitter);
        payment.setStatus("PENDING_VERIFICATION");
        return savingsRepo.save(payment);
    }

    @Transactional
    public SavingsPayment verifyPayment(Long paymentId, User verifier, boolean approve, String note) {
        SavingsPayment payment = savingsRepo.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Savings payment not found"));
        if ("VERIFIED".equals(payment.getStatus()) || "PARTIALLY_PAID".equals(payment.getStatus())) {
            throw new BadRequestException("Payment is already verified");
        }
        if (!"PENDING_VERIFICATION".equals(payment.getStatus())) {
            throw new BadRequestException("Only pending payments can be verified");
        }
        if (approve) {
            payment.setStatus(payment.getPaidAmount().compareTo(payment.getExpectedAmount()) >= 0 ? "VERIFIED" : "PARTIALLY_PAID");
            payment.setVerifiedBy(verifier);
            payment.setVerifiedAt(Instant.now());
            txService.record("SAVINGS_DEPOSIT", "IN", payment.getPaidAmount(), payment.getMember(),
                    "SAVINGS_PAYMENT", payment.getId(),
                    "Savings " + payment.getContributionMonth() + " slot " + payment.getSlot().getSlotNumber() + " (" + payment.getMember().getMembershipNumber() + ")",
                    verifier);
        } else {
            payment.setStatus("REJECTED");
            payment.setVerifiedBy(verifier);
            payment.setVerifiedAt(Instant.now());
            payment.setNotes((payment.getNotes() == null ? "" : payment.getNotes() + " | ") + "Rejected: " + (note == null ? "" : note));
        }
        return savingsRepo.save(payment);
    }

    @Transactional(readOnly = true)
    public List<SavingsPayment> listAll() { return savingsRepo.findAll(); }
    @Transactional(readOnly = true)
    public List<SavingsPayment> listByMember(Long memberId) { return savingsRepo.findByMemberIdOrderByContributionMonthDesc(memberId); }
    @Transactional(readOnly = true)
    public List<SavingsPayment> listByStatus(String status) { return savingsRepo.findByStatusOrderByCreatedAtDesc(status); }
    @Transactional(readOnly = true)
    public SavingsPayment get(Long id) { return savingsRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Savings payment not found")); }

    private String generateReference(String membership, LocalDate month, int slot) {
        String base = "SAV-" + membership + "-" + month.format(DateTimeFormatter.ofPattern("yyyyMM")) + "-S" + slot;
        String ref = base;
        int i = 1;
        while (savingsRepo.existsByReference(ref)) {
            ref = base + "-" + i++;
            if (i > 50) { ref = "SAV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(); break; }
        }
        return ref;
    }
}
