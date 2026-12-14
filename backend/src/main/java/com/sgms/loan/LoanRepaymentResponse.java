package com.sgms.loan;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public class LoanRepaymentResponse {
    public Long id;
    public Long loanId;
    public String loanNumber;
    public String receiptNumber;
    public LocalDate paymentDate;
    public BigDecimal amount;
    public BigDecimal principalComponent;
    public BigDecimal interestComponent;
    public String paymentMethod;
    public String reference;
    public String notes;
    public Instant createdAt;

    public static LoanRepaymentResponse from(LoanRepayment r) {
        LoanRepaymentResponse x = new LoanRepaymentResponse();
        x.id = r.getId();
        x.loanId = r.getLoan().getId();
        x.loanNumber = r.getLoan().getLoanNumber();
        x.receiptNumber = r.getReceiptNumber();
        x.paymentDate = r.getPaymentDate();
        x.amount = r.getAmount();
        x.principalComponent = r.getPrincipalComponent();
        x.interestComponent = r.getInterestComponent();
        x.paymentMethod = r.getPaymentMethod();
        x.reference = r.getReference();
        x.notes = r.getNotes();
        x.createdAt = r.getCreatedAt();
        return x;
    }
}
