package com.sgms.member;

import com.sgms.common.ApiResponse;
import com.sgms.common.CurrentUserService;
import com.sgms.user.User;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/members")
public class MemberController {
    private final MemberService memberService;
    private final CurrentUserService currentUserService;

    public MemberController(MemberService memberService, CurrentUserService currentUserService) {
        this.memberService = memberService;
        this.currentUserService = currentUserService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','CHAIRPERSON')")
    public ResponseEntity<ApiResponse<MemberResponse>> create(@Valid @RequestBody MemberCreateRequest request) {
        User creator = currentUserService.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("Member registered", memberService.createMember(request, creator)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','CHAIRPERSON','SECRETARY','TREASURER')")
    public ResponseEntity<ApiResponse<List<MemberResponse>>> list() {
        return ResponseEntity.ok(ApiResponse.ok(memberService.listMembers()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','CHAIRPERSON','SECRETARY','TREASURER') or @ownershipService.isOwnMember(#id)")
    public ResponseEntity<ApiResponse<MemberResponse>> get(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(memberService.getMember(id)));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('MEMBER')")
    public ResponseEntity<ApiResponse<MemberResponse>> me() {
        User user = currentUserService.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok(memberService.getByUserId(user.getId())));
    }

    @PostMapping("/{id}/slots")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','CHAIRPERSON')")
    public ResponseEntity<ApiResponse<MemberResponse>> addSlot(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        BigDecimal amount = body.get("monthlyAmount") != null ? new BigDecimal(body.get("monthlyAmount").toString()) : null;
        return ResponseEntity.ok(ApiResponse.ok("Slot added", memberService.addSlot(id, amount)));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','CHAIRPERSON')")
    public ResponseEntity<ApiResponse<MemberResponse>> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(ApiResponse.ok("Status updated", memberService.updateStatus(id, body.get("status"))));
    }
}
