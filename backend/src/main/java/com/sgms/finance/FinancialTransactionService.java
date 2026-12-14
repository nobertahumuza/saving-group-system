package com.sgms.finance;

import com.sgms.member.Member;
import com.sgms.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class FinancialTransactionService {
    private final FinancialTransactionRepository repo;

    public FinancialTransactionService(FinancialTransactionRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public FinancialTransaction record(String txType, String direction, BigDecimal amount, Member member,
                                       String relatedType, Long relatedId, String description, User recordedBy) {
        FinancialTransaction tx = new FinancialTransaction();
        tx.setTxRef(generateRef(txType));
        tx.setTxType(txType);
        tx.setDirection(direction);
        tx.setAmount(amount);
        tx.setMember(member);
        tx.setRelatedEntityType(relatedType);
        tx.setRelatedEntityId(relatedId);
        tx.setDescription(description);
        tx.setRecordedBy(recordedBy);
        return repo.save(tx);
    }

    @Transactional
    public FinancialTransaction reverse(FinancialTransaction original, String reason, User recordedBy) {
        FinancialTransaction reversal = new FinancialTransaction();
        reversal.setTxRef(generateRef("REVERSAL"));
        reversal.setTxType("REVERSAL");
        reversal.setDirection("IN".equals(original.getDirection()) ? "OUT" : "IN");
        reversal.setAmount(original.getAmount());
        reversal.setMember(original.getMember());
        reversal.setRelatedEntityType(original.getRelatedEntityType());
        reversal.setRelatedEntityId(original.getRelatedEntityId());
        reversal.setDescription("Reversal of " + original.getTxRef() + ": " + reason);
        reversal.setRecordedBy(recordedBy);
        reversal.setReversedOf(original);
        return repo.save(reversal);
    }

    private String generateRef(String type) {
        String date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String shortType = type.length() > 3 ? type.substring(0, 3) : type;
        String rand = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        return "TX-" + shortType + "-" + date + "-" + rand;
    }
}
