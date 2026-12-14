package com.sgms.loan;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public class LoanResponse {
    public Long id;
    public String loanNumber;
    public Long memberId;
    public String memberName;
    public String membershipNumber;
    public BigDecimal principalAmount;
    public BigDecimal interestRateMonthly;
    public String purpose;
    public LocalDate applicationDate;
    public int repaymentPeriodMonths;
    public String status;
    public String guarantorNames;
    public LocalDate dueDate;
    public BigDecimal totalInterestExpected;
    public BigDecimal totalPayable;
    public BigDecimal outstandingPrincipal;
    public BigDecimal outstandingInterest;
    public Instant createdAt;

    public static LoanResponse from(Loan l) {
        LoanResponse r = new LoanResponse();
        r.id = l.getId();
        r.loanNumber = l.getLoanNumber();
        r.memberId = l.getMember().getId();
        r.memberName = l.getMember().getFullName();
        r.membershipNumber = l.getMember().getMembershipNumber();
        r.principalAmount = l.getPrincipalAmount();
        r.interestRateMonthly = l.getInterestRateMonthly();
        r.purpose = l.getPurpose();
        r.applicationDate = l.getApplicationDate();
        r.repaymentPeriodMonths = l.getRepaymentPeriodMonths();
        r.status = l.getStatus();
        r.guarantorNames = l.getGuarantorNames();
        r.dueDate = l.getDueDate();
        r.totalInterestExpected = l.getTotalInterestExpected();
        r.totalPayable = l.getTotalPayable();
        r.outstandingPrincipal = l.getOutstandingPrincipal();
        r.outstandingInterest = l.getOutstandingInterest();
        r.createdAt = l.getCreatedAt();
        return r;
    }
}
