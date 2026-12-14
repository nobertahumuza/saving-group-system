package com.sgms.finance;

import com.sgms.member.Member;
import com.sgms.user.User;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
@Entity
@Table(name = "exit_requests")
public class ExitRequest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "member_id", nullable = false)
    private Member member;
    @Column(name = "request_date", nullable = false)
    private LocalDate requestDate = LocalDate.now();
    @Column(length = 500)
    private String reason;
    @Column(name = "total_savings", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalSavings = BigDecimal.ZERO;
    @Column(name = "outstanding_loan_principal", nullable = false, precision = 14, scale = 2)
    private BigDecimal outstandingLoanPrincipal = BigDecimal.ZERO;
    @Column(name = "outstanding_interest", nullable = false, precision = 14, scale = 2)
    private BigDecimal outstandingInterest = BigDecimal.ZERO;
    @Column(name = "unpaid_obligations", nullable = false, precision = 14, scale = 2)
    private BigDecimal unpaidObligations = BigDecimal.ZERO;
    @Column(name = "exit_fine", nullable = false, precision = 14, scale = 2)
    private BigDecimal exitFine = BigDecimal.ZERO;
    @Column(name = "net_settlement", nullable = false, precision = 14, scale = 2)
    private BigDecimal netSettlement = BigDecimal.ZERO;
    @Column(nullable = false, length = 30)
    private String status = "PENDING"; // PENDING, APPROVED, REJECTED, SETTLED
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "reviewed_by")
    private User reviewedBy;
    @Column(name = "reviewed_at")
    private Instant reviewedAt;
    @Column(name = "review_note", length = 500)
    private String reviewNote;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public Member getMember() { return member; }
    public void setMember(Member member) { this.member = member; }
    public LocalDate getRequestDate() { return requestDate; }
    public void setRequestDate(LocalDate requestDate) { this.requestDate = requestDate; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public BigDecimal getTotalSavings() { return totalSavings; }
    public void setTotalSavings(BigDecimal totalSavings) { this.totalSavings = totalSavings; }
    public BigDecimal getOutstandingLoanPrincipal() { return outstandingLoanPrincipal; }
    public void setOutstandingLoanPrincipal(BigDecimal outstandingLoanPrincipal) { this.outstandingLoanPrincipal = outstandingLoanPrincipal; }
    public BigDecimal getOutstandingInterest() { return outstandingInterest; }
    public void setOutstandingInterest(BigDecimal outstandingInterest) { this.outstandingInterest = outstandingInterest; }
    public BigDecimal getUnpaidObligations() { return unpaidObligations; }
    public void setUnpaidObligations(BigDecimal unpaidObligations) { this.unpaidObligations = unpaidObligations; }
    public BigDecimal getExitFine() { return exitFine; }
    public void setExitFine(BigDecimal exitFine) { this.exitFine = exitFine; }
    public BigDecimal getNetSettlement() { return netSettlement; }
    public void setNetSettlement(BigDecimal netSettlement) { this.netSettlement = netSettlement; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public User getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(User reviewedBy) { this.reviewedBy = reviewedBy; }
    public Instant getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(Instant reviewedAt) { this.reviewedAt = reviewedAt; }
    public String getReviewNote() { return reviewNote; }
    public void setReviewNote(String reviewNote) { this.reviewNote = reviewNote; }
    public Instant getCreatedAt() { return createdAt; }
}

