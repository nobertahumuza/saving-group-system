package com.sgms.auth;

import com.sgms.common.ApiResponse;
import com.sgms.member.Member;
import com.sgms.member.MemberRepository;
import com.sgms.security.JwtService;
import com.sgms.user.User;
import com.sgms.user.UserRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final MemberRepository memberRepository;

    public AuthController(AuthenticationManager authenticationManager, UserDetailsService userDetailsService,
                          JwtService jwtService, UserRepository userRepository, MemberRepository memberRepository) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.memberRepository = memberRepository;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail().toLowerCase().trim(), request.getPassword()));
        UserDetails userDetails = (UserDetails) auth.getPrincipal();
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        Set<String> roles = user.getRoles().stream().map(r -> r.getName()).collect(Collectors.toSet());
        Long memberId = memberRepository.findByUserId(user.getId()).map(Member::getId).orElse(null);
        String token = jwtService.generateToken(userDetails, Map.of(
                "uid", user.getId(),
                "roles", roles,
                "name", user.getFullName()
        ));
        AuthResponse resp = new AuthResponse(token, user.getId(), user.getEmail(), user.getFullName(), roles, memberId, user.isMustChangePassword());
        return ResponseEntity.ok(ApiResponse.ok("Login successful", resp));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<AuthResponse>> me(Authentication authentication) {
        if (authentication == null) return ResponseEntity.status(401).body(ApiResponse.error("Unauthorized"));
        User user = userRepository.findByEmail(authentication.getName()).orElseThrow();
        Set<String> roles = user.getRoles().stream().map(r -> r.getName()).collect(Collectors.toSet());
        Long memberId = memberRepository.findByUserId(user.getId()).map(Member::getId).orElse(null);
        AuthResponse resp = new AuthResponse(null, user.getId(), user.getEmail(), user.getFullName(), roles, memberId, user.isMustChangePassword());
        return ResponseEntity.ok(ApiResponse.ok(resp));
    }
}
