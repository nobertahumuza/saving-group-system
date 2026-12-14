package com.sgms.notification;

import com.sgms.member.Member;
import com.sgms.member.MemberRepository;
import com.sgms.savings.SavingsPayment;
import com.sgms.savings.SavingsPaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class NotificationScheduler {
    private static final Logger log = LoggerFactory.getLogger(NotificationScheduler.class);
    private final NotificationService notificationService;
    private final MemberRepository memberRepository;
    private final SavingsPaymentRepository savingsRepo;

    public NotificationScheduler(NotificationService notificationService, MemberRepository memberRepository, SavingsPaymentRepository savingsRepo) {
        this.notificationService = notificationService;
        this.memberRepository = memberRepository;
        this.savingsRepo = savingsRepo;
    }

    // Run daily at 08:00 server time
    @Scheduled(cron = "0 0 8 * * *")
    public void dailyReminders() {
        LocalDate today = LocalDate.now();
        int day = today.getDayOfMonth();
        LocalDate month = today.withDayOfMonth(1);
        List<Member> activeMembers = memberRepository.findAll().stream().filter(m -> "ACTIVE".equals(m.getStatus())).toList();

        if (day == 14) {
            notifyAll(activeMembers, "SAVINGS_REMINDER", "Savings reminder",
                    "Savings collection opens tomorrow (15th). Please prepare your monthly contribution.");
        } else if (day == 15) {
            notifyAll(activeMembers, "SAVINGS_OPEN", "Savings window open",
                    "Savings collection is now open (15th-18th). Submit your contribution and upload payment evidence.");
        } else if (day == 17) {
            for (Member m : activeMembers) {
                boolean hasUnpaid = savingsRepo.findByMemberIdOrderByContributionMonthDesc(m.getId()).stream()
                        .filter(p -> month.equals(p.getContributionMonth()))
                        .anyMatch(p -> !"VERIFIED".equals(p.getStatus()) && !"PARTIALLY_PAID".equals(p.getStatus()));
                // also notify if no record for month
                boolean hasRecord = savingsRepo.findByMemberIdOrderByContributionMonthDesc(m.getId()).stream()
                        .anyMatch(p -> month.equals(p.getContributionMonth()));
                if (hasUnpaid || !hasRecord) {
                    notificationService.notifyMember(m, "SAVINGS_REMINDER", "Unpaid contribution reminder",
                            "You still have unpaid savings for " + month.getMonth() + " " + month.getYear() + ". Please pay before the 18th.");
                }
            }
        } else if (day == 18) {
            notifyAll(activeMembers, "SAVINGS_FINAL", "Final savings reminder / Loan day",
                    "Today is the final day for savings collection and the loan application day. Submit savings or loan requests as needed.");
        }
        log.info("Daily notification check completed for day {}", day);
    }

    private void notifyAll(List<Member> members, String type, String title, String message) {
        for (Member m : members) {
            notificationService.notifyMember(m, type, title, message);
        }
    }
}
