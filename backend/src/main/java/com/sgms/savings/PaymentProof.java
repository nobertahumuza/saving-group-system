package com.sgms.savings;

import com.sgms.user.User;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.Instant;

@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
@Entity
@Table(name = "payment_proofs")
public class PaymentProof {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "savings_payment_id")
    private SavingsPayment savingsPayment;

    @Column(name = "loan_repayment_id")
    private Long loanRepaymentId;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "uploaded_by", nullable = false)
    private User uploadedBy;

    @Column(name = "file_name", nullable = false)
    private String fileName;
    @Column(name = "original_name", nullable = false)
    private String originalName;
    @Column(name = "content_type", length = 100)
    private String contentType;
    @Column(name = "file_size")
    private Long fileSize;
    @Column(name = "storage_path", nullable = false, length = 500)
    private String storagePath;
    @Column(nullable = false, length = 30)
    private String status = "PENDING"; // PENDING, VERIFIED, REJECTED
    @Column(name = "reviewer_note", length = 500)
    private String reviewerNote;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "reviewed_by")
    private User reviewedBy;
    @Column(name = "reviewed_at")
    private Instant reviewedAt;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public SavingsPayment getSavingsPayment() { return savingsPayment; }
    public void setSavingsPayment(SavingsPayment savingsPayment) { this.savingsPayment = savingsPayment; }
    public Long getLoanRepaymentId() { return loanRepaymentId; }
    public void setLoanRepaymentId(Long loanRepaymentId) { this.loanRepaymentId = loanRepaymentId; }
    public User getUploadedBy() { return uploadedBy; }
    public void setUploadedBy(User uploadedBy) { this.uploadedBy = uploadedBy; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public String getOriginalName() { return originalName; }
    public void setOriginalName(String originalName) { this.originalName = originalName; }
    public String getContentType() { return contentType; }
    public void setContentType(String contentType) { this.contentType = contentType; }
    public Long getFileSize() { return fileSize; }
    public void setFileSize(Long fileSize) { this.fileSize = fileSize; }
    public String getStoragePath() { return storagePath; }
    public void setStoragePath(String storagePath) { this.storagePath = storagePath; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getReviewerNote() { return reviewerNote; }
    public void setReviewerNote(String reviewerNote) { this.reviewerNote = reviewerNote; }
    public User getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(User reviewedBy) { this.reviewedBy = reviewedBy; }
    public Instant getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(Instant reviewedAt) { this.reviewedAt = reviewedAt; }
    public Instant getCreatedAt() { return createdAt; }
}

