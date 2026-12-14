package com.sgms.loan;

import com.sgms.member.Member;
import com.sgms.user.User;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
@Entity
@Table(name = "loans")
public class Loan {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Column(name = "loan_number", nullable = false, unique = true, length = 40)
    private String loanNumber;

    @Column(name = "principal_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal principalAmount;

    @Column(name = "interest_rate_monthly", nullable = false, precision = 6, scale = 4)
    private BigDecimal interestRateMonthly = new BigDecimal("0.1000");

    @Column(length = 500)
    private String purpose;

    @Column(name = "application_date", nullable = false)
    private LocalDate applicationDate = LocalDate.now();

    @Column(name = "repayment_period_months", nullable = false)
    private int repaymentPeriodMonths;

    @Column(nullable = false, length = 30)
    private String status = "SUBMITTED"; // SUBMITTED, UNDER_REVIEW, APPROVED, REJECTED, DISBURSED, COMPLETED

    @Column(name = "guarantor_names", length = 500)
    private String guarantorNames;

    @Column(name = "supporting_document_path", length = 500)
    private String supportingDocumentPath;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "approved_by")
    private User approvedBy;
    @Column(name = "approved_at")
    private Instant approvedAt;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "disbursed_by")
    private User disbursedBy;
    @Column(name = "disbursed_at")
    private Instant disbursedAt;
    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "total_interest_expected", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalInterestExpected = BigDecimal.ZERO;
    @Column(name = "total_payable", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalPayable = BigDecimal.ZERO;
    @Column(name = "outstanding_principal", nullable = false, precision = 14, scale = 2)
    private BigDecimal outstandingPrincipal = BigDecimal.ZERO;
    @Column(name = "outstanding_interest", nullable = false, precision = 14, scale = 2)
    private BigDecimal outstandingInterest = BigDecimal.ZERO;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();
    @PreUpdate public void preUpdate(){ this.updatedAt = Instant.now(); }

    public Long getId() { return id; }
    public Member getMember() { return member; }
    public void setMember(Member member) { this.member = member; }
    public String getLoanNumber() { return loanNumber; }
    public void setLoanNumber(String loanNumber) { this.loanNumber = loanNumber; }
    public BigDecimal getPrincipalAmount() { return principalAmount; }
    public void setPrincipalAmount(BigDecimal principalAmount) { this.principalAmount = principalAmount; }
    public BigDecimal getInterestRateMonthly() { return interestRateMonthly; }
    public void setInterestRateMonthly(BigDecimal interestRateMonthly) { this.interestRateMonthly = interestRateMonthly; }
    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }
    public LocalDate getApplicationDate() { return applicationDate; }
    public void setApplicationDate(LocalDate applicationDate) { this.applicationDate = applicationDate; }
    public int getRepaymentPeriodMonths() { return repaymentPeriodMonths; }
    public void setRepaymentPeriodMonths(int repaymentPeriodMonths) { this.repaymentPeriodMonths = repaymentPeriodMonths; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getGuarantorNames() { return guarantorNames; }
    public void setGuarantorNames(String guarantorNames) { this.guarantorNames = guarantorNames; }
    public String getSupportingDocumentPath() { return supportingDocumentPath; }
    public void setSupportingDocumentPath(String supportingDocumentPath) { this.supportingDocumentPath = supportingDocumentPath; }
    public User getApprovedBy() { return approvedBy; }
    public void setApprovedBy(User approvedBy) { this.approvedBy = approvedBy; }
    public Instant getApprovedAt() { return approvedAt; }
    public void setApprovedAt(Instant approvedAt) { this.approvedAt = approvedAt; }
    public User getDisbursedBy() { return disbursedBy; }
    public void setDisbursedBy(User disbursedBy) { this.disbursedBy = disbursedBy; }
    public Instant getDisbursedAt() { return disbursedAt; }
    public void setDisbursedAt(Instant disbursedAt) { this.disbursedAt = disbursedAt; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public BigDecimal getTotalInterestExpected() { return totalInterestExpected; }
    public void setTotalInterestExpected(BigDecimal totalInterestExpected) { this.totalInterestExpected = totalInterestExpected; }
    public BigDecimal getTotalPayable() { return totalPayable; }
    public void setTotalPayable(BigDecimal totalPayable) { this.totalPayable = totalPayable; }
    public BigDecimal getOutstandingPrincipal() { return outstandingPrincipal; }
    public void setOutstandingPrincipal(BigDecimal outstandingPrincipal) { this.outstandingPrincipal = outstandingPrincipal; }
    public BigDecimal getOutstandingInterest() { return outstandingInterest; }
    public void setOutstandingInterest(BigDecimal outstandingInterest) { this.outstandingInterest = outstandingInterest; }
    public Instant getCreatedAt() { return createdAt; }
}

