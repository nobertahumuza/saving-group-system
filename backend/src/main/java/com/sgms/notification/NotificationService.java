package com.sgms.notification;

import com.sgms.member.Member;
import com.sgms.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {
    private final NotificationRepository repo;
    public NotificationService(NotificationRepository repo) { this.repo = repo; }

    @Transactional
    public Notification notifyUser(User user, String type, String title, String message) {
        Notification n = new Notification();
        n.setUser(user);
        n.setType(type);
        n.setTitle(title);
        n.setMessage(message);
        return repo.save(n);
    }

    @Transactional
    public Notification notifyMember(Member member, String type, String title, String message) {
        Notification n = new Notification();
        n.setMember(member);
        n.setUser(member.getUser());
        n.setType(type);
        n.setTitle(title);
        n.setMessage(message);
        return repo.save(n);
    }

    @Transactional(readOnly = true)
    public List<Notification> forUser(Long userId) { return repo.findByUserIdOrderByCreatedAtDesc(userId); }

    @Transactional
    public void markRead(Long id, Long userId) {
        repo.findById(id).ifPresent(n -> {
            if (n.getUser() != null && n.getUser().getId().equals(userId)) {
                n.setRead(true);
                repo.save(n);
            }
        });
    }
}
