package com.sgms.finance;

import com.sgms.member.Member;
import com.sgms.user.User;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.time.Instant;

@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
@Entity
@Table(name = "financial_transactions")
public class FinancialTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tx_ref", nullable = false, unique = true, length = 60)
    private String txRef;

    @Column(name = "tx_type", nullable = false, length = 50)
    private String txType; // SAVINGS_DEPOSIT, LOAN_DISBURSEMENT, LOAN_REPAYMENT, INTEREST_PAYMENT, FINE_PAYMENT, EXPENSE, WITHDRAWAL, ADJUSTMENT, REVERSAL

    @Column(nullable = false, length = 10)
    private String direction; // IN, OUT

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal amount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")
    private Member member;

    @Column(name = "related_entity_type", length = 50)
    private String relatedEntityType;

    @Column(name = "related_entity_id")
    private Long relatedEntityId;

    @Column(length = 500)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recorded_by")
    private User recordedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reversed_of")
    private FinancialTransaction reversedOf;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public String getTxRef() { return txRef; }
    public void setTxRef(String txRef) { this.txRef = txRef; }
    public String getTxType() { return txType; }
    public void setTxType(String txType) { this.txType = txType; }
    public String getDirection() { return direction; }
    public void setDirection(String direction) { this.direction = direction; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public Member getMember() { return member; }
    public void setMember(Member member) { this.member = member; }
    public String getRelatedEntityType() { return relatedEntityType; }
    public void setRelatedEntityType(String relatedEntityType) { this.relatedEntityType = relatedEntityType; }
    public Long getRelatedEntityId() { return relatedEntityId; }
    public void setRelatedEntityId(Long relatedEntityId) { this.relatedEntityId = relatedEntityId; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public User getRecordedBy() { return recordedBy; }
    public void setRecordedBy(User recordedBy) { this.recordedBy = recordedBy; }
    public FinancialTransaction getReversedOf() { return reversedOf; }
    public void setReversedOf(FinancialTransaction reversedOf) { this.reversedOf = reversedOf; }
    public Instant getCreatedAt() { return createdAt; }
}

