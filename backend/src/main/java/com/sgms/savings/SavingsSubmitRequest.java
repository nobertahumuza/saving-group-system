package com.sgms.savings;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public class SavingsSubmitRequest {
    @NotNull
    private Long slotId;
    @NotNull
    private LocalDate contributionMonth; // any day in month; normalized to first day
    @NotNull
    private BigDecimal paidAmount;
    private String paymentMethod;
    private String notes;
    // reference generated server-side if not provided
    private String reference;

    public Long getSlotId() { return slotId; }
    public void setSlotId(Long slotId) { this.slotId = slotId; }
    public LocalDate getContributionMonth() { return contributionMonth; }
    public void setContributionMonth(LocalDate contributionMonth) { this.contributionMonth = contributionMonth; }
    public BigDecimal getPaidAmount() { return paidAmount; }
    public void setPaidAmount(BigDecimal paidAmount) { this.paidAmount = paidAmount; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }
}
