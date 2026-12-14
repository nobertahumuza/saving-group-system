package com.sgms.savings;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public class SavingsResponse {
    public Long id;
    public Long memberId;
    public String memberName;
    public String membershipNumber;
    public Long slotId;
    public int slotNumber;
    public LocalDate contributionMonth;
    public BigDecimal expectedAmount;
    public BigDecimal paidAmount;
    public String status;
    public String paymentMethod;
    public String reference;
    public String notes;
    public Instant createdAt;
    public Instant verifiedAt;

    public static SavingsResponse from(SavingsPayment p) {
        SavingsResponse r = new SavingsResponse();
        r.id = p.getId();
        r.memberId = p.getMember().getId();
        r.memberName = p.getMember().getFullName();
        r.membershipNumber = p.getMember().getMembershipNumber();
        r.slotId = p.getSlot().getId();
        r.slotNumber = p.getSlot().getSlotNumber();
        r.contributionMonth = p.getContributionMonth();
        r.expectedAmount = p.getExpectedAmount();
        r.paidAmount = p.getPaidAmount();
        r.status = p.getStatus();
        r.paymentMethod = p.getPaymentMethod();
        r.reference = p.getReference();
        r.notes = p.getNotes();
        r.createdAt = p.getCreatedAt();
        r.verifiedAt = p.getVerifiedAt();
        return r;
    }
}
