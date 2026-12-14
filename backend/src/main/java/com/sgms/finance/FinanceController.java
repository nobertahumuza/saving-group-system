package com.sgms.finance;

import com.sgms.common.ApiResponse;
import com.sgms.common.CurrentUserService;
import com.sgms.member.Member;
import com.sgms.user.User;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/finance")
public class FinanceController {
    private final ExitFineService exitFineService;
    private final FinancialTransactionRepository txRepo;
    private final SystemSettingService settings;
    private final CurrentUserService currentUserService;

    public FinanceController(ExitFineService exitFineService, FinancialTransactionRepository txRepo,
                             SystemSettingService settings, CurrentUserService currentUserService) {
        this.exitFineService = exitFineService;
        this.txRepo = txRepo;
        this.settings = settings;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/transactions")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','TREASURER','CHAIRPERSON')")
    public ResponseEntity<ApiResponse<List<FinancialTransaction>>> transactions() {
        return ResponseEntity.ok(ApiResponse.ok(txRepo.findTop200ByOrderByCreatedAtDesc()));
    }

    @GetMapping("/transactions/my")
    @PreAuthorize("hasRole('MEMBER')")
    public ResponseEntity<ApiResponse<List<FinancialTransaction>>> myTransactions() {
        Member me = currentUserService.getCurrentMember();
        return ResponseEntity.ok(ApiResponse.ok(txRepo.findByMemberIdOrderByCreatedAtDesc(me.getId())));
    }

    @PostMapping("/fines")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','TREASURER')")
    public ResponseEntity<ApiResponse<Fine>> createFine(@RequestBody Map<String, Object> body) {
        User actor = currentUserService.getCurrentUser();
        Long memberId = Long.valueOf(body.get("memberId").toString());
        String type = body.getOrDefault("fineType", "OTHER").toString();
        BigDecimal amount = new BigDecimal(body.get("amount").toString());
        String reason = body.get("reason") != null ? body.get("reason").toString() : null;
        return ResponseEntity.ok(ApiResponse.ok("Fine created", exitFineService.createFine(memberId, type, amount, reason, actor)));
    }

    @PostMapping("/fines/{id}/pay")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','TREASURER')")
    public ResponseEntity<ApiResponse<Fine>> payFine(@PathVariable Long id) {
        User actor = currentUserService.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("Fine paid", exitFineService.payFine(id, actor)));
    }

    @GetMapping("/fines")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','TREASURER','CHAIRPERSON','SECRETARY')")
    public ResponseEntity<ApiResponse<List<Fine>>> fines() {
        return ResponseEntity.ok(ApiResponse.ok(exitFineService.listFines()));
    }

    @GetMapping("/fines/my")
    @PreAuthorize("hasRole('MEMBER')")
    public ResponseEntity<ApiResponse<List<Fine>>> myFines() {
        Member me = currentUserService.getCurrentMember();
        return ResponseEntity.ok(ApiResponse.ok(exitFineService.listFinesForMember(me.getId())));
    }

    @PostMapping("/exit-requests")
    @PreAuthorize("hasRole('MEMBER')")
    public ResponseEntity<ApiResponse<ExitRequest>> requestExit(@RequestBody Map<String, String> body) {
        Member me = currentUserService.getCurrentMember();
        return ResponseEntity.ok(ApiResponse.ok("Exit request submitted", exitFineService.requestExit(me.getId(), body.get("reason"))));
    }

    @PostMapping("/exit-requests/{id}/review")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','CHAIRPERSON')")
    public ResponseEntity<ApiResponse<ExitRequest>> reviewExit(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        User actor = currentUserService.getCurrentUser();
        boolean approve = Boolean.TRUE.equals(body.get("approve"));
        String note = body.get("note") != null ? body.get("note").toString() : null;
        return ResponseEntity.ok(ApiResponse.ok(approve ? "Exit approved" : "Exit rejected", exitFineService.reviewExit(id, actor, approve, note)));
    }

    @GetMapping("/exit-requests")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','CHAIRPERSON','SECRETARY')")
    public ResponseEntity<ApiResponse<List<ExitRequest>>> exitRequests() {
        return ResponseEntity.ok(ApiResponse.ok(exitFineService.listExitRequests()));
    }

    @GetMapping("/exit-requests/my")
    @PreAuthorize("hasRole('MEMBER')")
    public ResponseEntity<ApiResponse<List<ExitRequest>>> myExitRequests() {
        Member me = currentUserService.getCurrentMember();
        return ResponseEntity.ok(ApiResponse.ok(exitFineService.listExitRequestsForMember(me.getId())));
    }

    @GetMapping("/settings")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','CHAIRPERSON','TREASURER','SECRETARY')")
    public ResponseEntity<ApiResponse<Map<String, String>>> getSettings() {
        return ResponseEntity.ok(ApiResponse.ok(Map.of(
                "DEFAULT_SLOT_AMOUNT", settings.get("DEFAULT_SLOT_AMOUNT", "10000"),
                "LOAN_INTEREST_RATE_MONTHLY", settings.get("LOAN_INTEREST_RATE_MONTHLY", "0.10"),
                "SAVINGS_OPEN_DAY", settings.get("SAVINGS_OPEN_DAY", "15"),
                "SAVINGS_CLOSE_DAY", settings.get("SAVINGS_CLOSE_DAY", "18"),
                "EXIT_FINE_DEFAULT", settings.get("EXIT_FINE_DEFAULT", "20000"),
                "CURRENCY", settings.get("CURRENCY", "UGX")
        )));
    }

    @PutMapping("/settings")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<ApiResponse<Map<String, String>>> updateSettings(@RequestBody Map<String, String> body) {
        for (Map.Entry<String, String> e : body.entrySet()) {
            settings.set(e.getKey(), e.getValue());
        }
        return getSettings();
    }
}
