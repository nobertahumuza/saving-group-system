package com.sgms.savings;

import com.sgms.common.ApiResponse;
import com.sgms.common.CurrentUserService;
import com.sgms.common.FileStorageService;
import com.sgms.member.Member;
import com.sgms.user.User;
import jakarta.validation.Valid;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/savings")
public class SavingsController {
    private final SavingsService savingsService;
    private final CurrentUserService currentUserService;
    private final FileStorageService fileStorageService;
    private final PaymentProofRepository proofRepository;

    public SavingsController(SavingsService savingsService, CurrentUserService currentUserService,
                             FileStorageService fileStorageService, PaymentProofRepository proofRepository) {
        this.savingsService = savingsService;
        this.currentUserService = currentUserService;
        this.fileStorageService = fileStorageService;
        this.proofRepository = proofRepository;
    }

    @PostMapping("/submit")
    @PreAuthorize("hasAnyRole('MEMBER','TREASURER','ADMINISTRATOR')")
    public ResponseEntity<ApiResponse<SavingsResponse>> submit(@Valid @RequestBody SavingsSubmitRequest req) {
        User user = currentUserService.getCurrentUser();
        Member actingMember = null;
        boolean enforceWindow = false;
        if (currentUserService.hasRole("MEMBER") && !currentUserService.hasRole("ADMINISTRATOR") && !currentUserService.hasRole("TREASURER")) {
            actingMember = currentUserService.getCurrentMember();
            enforceWindow = true; // members must follow window; officials can record anytime
        }
        SavingsPayment p = savingsService.submitPayment(req, user, actingMember, enforceWindow);
        return ResponseEntity.ok(ApiResponse.ok("Payment submitted for verification", SavingsResponse.from(p)));
    }

    @PostMapping("/{id}/proof")
    @PreAuthorize("hasAnyRole('MEMBER','TREASURER','ADMINISTRATOR')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> uploadProof(@PathVariable Long id, @RequestParam("file") MultipartFile file) throws IOException {
        SavingsPayment payment = savingsService.get(id);
        if (currentUserService.hasRole("MEMBER") && !currentUserService.hasRole("ADMINISTRATOR") && !currentUserService.hasRole("TREASURER")) {
            Member me = currentUserService.getCurrentMember();
            if (!payment.getMember().getId().equals(me.getId())) {
                return ResponseEntity.status(403).body(ApiResponse.error("Access denied"));
            }
        }
        User user = currentUserService.getCurrentUser();
        FileStorageService.StoredFile stored = fileStorageService.store(file, "savings");
        PaymentProof proof = new PaymentProof();
        proof.setSavingsPayment(payment);
        proof.setUploadedBy(user);
        proof.setFileName(stored.fileName());
        proof.setOriginalName(stored.originalName());
        proof.setContentType(stored.contentType());
        proof.setFileSize(stored.size());
        proof.setStoragePath(stored.storagePath());
        proof.setStatus("PENDING");
        proofRepository.save(proof);
        return ResponseEntity.ok(ApiResponse.ok("Proof uploaded", Map.of("proofId", proof.getId(), "fileName", proof.getOriginalName())));
    }

    @GetMapping("/{id}/proofs")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','TREASURER','CHAIRPERSON','SECRETARY','MEMBER')")
    public ResponseEntity<ApiResponse<List<PaymentProof>>> proofs(@PathVariable Long id) {
        SavingsPayment payment = savingsService.get(id);
        if (currentUserService.hasRole("MEMBER") && !currentUserService.hasRole("ADMINISTRATOR") && !currentUserService.hasRole("TREASURER") && !currentUserService.hasRole("CHAIRPERSON") && !currentUserService.hasRole("SECRETARY")) {
            Member me = currentUserService.getCurrentMember();
            if (!payment.getMember().getId().equals(me.getId())) {
                return ResponseEntity.status(403).body(ApiResponse.error("Access denied"));
            }
        }
        return ResponseEntity.ok(ApiResponse.ok(proofRepository.findBySavingsPaymentId(id)));
    }

    @GetMapping("/proofs/{proofId}/download")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','TREASURER','CHAIRPERSON','SECRETARY','MEMBER')")
    public ResponseEntity<Resource> downloadProof(@PathVariable Long proofId) {
        PaymentProof proof = proofRepository.findById(proofId).orElseThrow(() -> new com.sgms.common.ResourceNotFoundException("Proof not found"));
        if (currentUserService.hasRole("MEMBER") && !currentUserService.hasRole("ADMINISTRATOR") && !currentUserService.hasRole("TREASURER") && !currentUserService.hasRole("CHAIRPERSON") && !currentUserService.hasRole("SECRETARY")) {
            Member me = currentUserService.getCurrentMember();
            if (proof.getSavingsPayment() == null || !proof.getSavingsPayment().getMember().getId().equals(me.getId())) {
                return ResponseEntity.status(403).build();
            }
        }
        Path path = fileStorageService.load(proof.getStoragePath());
        Resource resource = new FileSystemResource(path);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(proof.getContentType() != null ? proof.getContentType() : "application/octet-stream"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + proof.getOriginalName() + "\"")
                .body(resource);
    }

    @PostMapping("/{id}/verify")
    @PreAuthorize("hasAnyRole('TREASURER','ADMINISTRATOR')")
    public ResponseEntity<ApiResponse<SavingsResponse>> verify(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        boolean approve = Boolean.TRUE.equals(body.get("approve"));
        String note = body.get("note") != null ? body.get("note").toString() : null;
        User verifier = currentUserService.getCurrentUser();
        SavingsPayment p = savingsService.verifyPayment(id, verifier, approve, note);
        return ResponseEntity.ok(ApiResponse.ok(approve ? "Payment verified" : "Payment rejected", SavingsResponse.from(p)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','TREASURER','CHAIRPERSON','SECRETARY')")
    public ResponseEntity<ApiResponse<List<SavingsResponse>>> list(@RequestParam(required = false) String status) {
        List<SavingsPayment> list = status != null ? savingsService.listByStatus(status) : savingsService.listAll();
        return ResponseEntity.ok(ApiResponse.ok(list.stream().map(SavingsResponse::from).toList()));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('MEMBER')")
    public ResponseEntity<ApiResponse<List<SavingsResponse>>> my() {
        Member member = currentUserService.getCurrentMember();
        return ResponseEntity.ok(ApiResponse.ok(savingsService.listByMember(member.getId()).stream().map(SavingsResponse::from).toList()));
    }

    @GetMapping("/member/{memberId}")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','TREASURER','CHAIRPERSON','SECRETARY') or @ownershipService.isOwnMember(#memberId)")
    public ResponseEntity<ApiResponse<List<SavingsResponse>>> byMember(@PathVariable Long memberId) {
        return ResponseEntity.ok(ApiResponse.ok(savingsService.listByMember(memberId).stream().map(SavingsResponse::from).toList()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','TREASURER','CHAIRPERSON','SECRETARY')")
    public ResponseEntity<ApiResponse<SavingsResponse>> get(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(SavingsResponse.from(savingsService.get(id))));
    }
}
