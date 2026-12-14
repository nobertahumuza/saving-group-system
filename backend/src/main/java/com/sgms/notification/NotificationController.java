package com.sgms.notification;

import com.sgms.common.ApiResponse;
import com.sgms.common.CurrentUserService;
import com.sgms.user.User;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService notificationService;
    private final CurrentUserService currentUserService;

    public NotificationController(NotificationService notificationService, CurrentUserService currentUserService) {
        this.notificationService = notificationService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> myNotifications() {
        User user = currentUserService.getCurrentUser();
        List<Map<String, Object>> list = notificationService.forUser(user.getId()).stream().map(n -> Map.<String, Object>of(
                "id", n.getId(),
                "title", n.getTitle(),
                "message", n.getMessage(),
                "type", n.getType(),
                "read", n.isRead(),
                "createdAt", n.getCreatedAt().toString()
        )).toList();
        return ResponseEntity.ok(ApiResponse.ok(list));
    }

    @PostMapping("/{id}/read")
    public ResponseEntity<ApiResponse<Void>> markRead(@PathVariable Long id) {
        User user = currentUserService.getCurrentUser();
        notificationService.markRead(id, user.getId());
        return ResponseEntity.ok(ApiResponse.ok("Marked as read", null));
    }
}
