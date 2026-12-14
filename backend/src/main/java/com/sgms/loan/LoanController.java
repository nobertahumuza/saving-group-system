package com.sgms.loan;

import com.sgms.common.ApiResponse;
import com.sgms.common.CurrentUserService;
import com.sgms.member.Member;
import com.sgms.user.User;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/loans")
public class LoanController {
    private final LoanService loanService;
    private final CurrentUserService currentUserService;

    public LoanController(LoanService loanService, CurrentUserService currentUserService) {
        this.loanService = loanService;
        this.currentUserService = currentUserService;
    }

    @PostMapping("/apply")
    @PreAuthorize("hasRole('MEMBER')")
    public ResponseEntity<ApiResponse<LoanResponse>> apply(@Valid @RequestBody LoanApplyRequest req) {
        Member me = currentUserService.getCurrentMember();
        Loan loan = loanService.apply(me.getId(), req);
        return ResponseEntity.ok(ApiResponse.ok("Loan application submitted", LoanResponse.from(loan)));
    }

    @PostMapping("/apply/{memberId}")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','SECRETARY')")
    public ResponseEntity<ApiResponse<LoanResponse>> applyForMember(@PathVariable Long memberId, @Valid @RequestBody LoanApplyRequest req) {
        Loan loan = loanService.apply(memberId, req);
        return ResponseEntity.ok(ApiResponse.ok("Loan application submitted", LoanResponse.from(loan)));
    }

    @PostMapping("/{id}/review")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','CHAIRPERSON')")
    public ResponseEntity<ApiResponse<LoanResponse>> review(@PathVariable Long id, @RequestBody Map<String, String> body) {
        User reviewer = currentUserService.getCurrentUser();
        String action = body.getOrDefault("action", "");
        Loan loan = loanService.review(id, reviewer, action, body.get("note"));
        return ResponseEntity.ok(ApiResponse.ok("Loan updated", LoanResponse.from(loan)));
    }

    @PostMapping("/{id}/disburse")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','TREASURER')")
    public ResponseEntity<ApiResponse<LoanResponse>> disburse(@PathVariable Long id) {
        User treasurer = currentUserService.getCurrentUser();
        Loan loan = loanService.disburse(id, treasurer);
        return ResponseEntity.ok(ApiResponse.ok("Loan disbursed", LoanResponse.from(loan)));
    }

    @PostMapping("/{id}/repay")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','TREASURER')")
    public ResponseEntity<ApiResponse<LoanRepayment>> repay(@PathVariable Long id, @Valid @RequestBody LoanRepaymentRequest req) {
        User recorder = currentUserService.getCurrentUser();
        LoanRepayment repayment = loanService.repay(id, req, recorder);
        return ResponseEntity.ok(ApiResponse.ok("Repayment recorded", repayment));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','TREASURER','CHAIRPERSON','SECRETARY')")
    public ResponseEntity<ApiResponse<List<LoanResponse>>> list() {
        return ResponseEntity.ok(ApiResponse.ok(loanService.listAll().stream().map(LoanResponse::from).toList()));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('MEMBER')")
    public ResponseEntity<ApiResponse<List<LoanResponse>>> my() {
        Member me = currentUserService.getCurrentMember();
        return ResponseEntity.ok(ApiResponse.ok(loanService.listByMember(me.getId()).stream().map(LoanResponse::from).toList()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','TREASURER','CHAIRPERSON','SECRETARY','MEMBER')")
    public ResponseEntity<ApiResponse<LoanResponse>> get(@PathVariable Long id) {
        Loan loan = loanService.get(id);
        if (currentUserService.hasRole("MEMBER") && !currentUserService.hasRole("ADMINISTRATOR") && !currentUserService.hasRole("TREASURER") && !currentUserService.hasRole("CHAIRPERSON") && !currentUserService.hasRole("SECRETARY")) {
            Member me = currentUserService.getCurrentMember();
            if (!loan.getMember().getId().equals(me.getId())) {
                return ResponseEntity.status(403).body(ApiResponse.error("Access denied"));
            }
        }
        return ResponseEntity.ok(ApiResponse.ok(LoanResponse.from(loan)));
    }

    @GetMapping("/{id}/repayments")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','TREASURER','CHAIRPERSON','SECRETARY','MEMBER')")
    public ResponseEntity<ApiResponse<List<LoanRepayment>>> repayments(@PathVariable Long id) {
        Loan loan = loanService.get(id);
        if (currentUserService.hasRole("MEMBER") && !currentUserService.hasRole("ADMINISTRATOR") && !currentUserService.hasRole("TREASURER") && !currentUserService.hasRole("CHAIRPERSON") && !currentUserService.hasRole("SECRETARY")) {
            Member me = currentUserService.getCurrentMember();
            if (!loan.getMember().getId().equals(me.getId())) {
                return ResponseEntity.status(403).body(ApiResponse.error("Access denied"));
            }
        }
        return ResponseEntity.ok(ApiResponse.ok(loanService.repayments(id)));
    }
}
