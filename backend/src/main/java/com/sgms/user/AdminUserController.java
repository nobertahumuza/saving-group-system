package com.sgms.user;

import com.sgms.common.ApiResponse;
import com.sgms.common.BadRequestException;
import com.sgms.common.ResourceNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMINISTRATOR')")
public class AdminUserController {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminUserController(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> list() {
        List<Map<String, Object>> users = userRepository.findAll().stream().map(this::toDto).toList();
        return ResponseEntity.ok(ApiResponse.ok(users));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> create(@Valid @RequestBody UserCreateRequest req) {
        String email = req.getEmail().toLowerCase().trim();
        if (userRepository.existsByEmail(email)) throw new BadRequestException("Email already exists");
        Set<Role> roles = resolveRoles(req.getRoles());
        User u = new User();
        u.setEmail(email);
        u.setFullName(req.getFullName().trim());
        u.setPhone(req.getPhone());
        u.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        u.setActive(true);
        u.setMustChangePassword(true);
        u.setRoles(roles);
        userRepository.save(u);
        return ResponseEntity.ok(ApiResponse.ok("User created", toDto(u)));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<Map<String, Object>>> status(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        User u = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (body.containsKey("active")) u.setActive(Boolean.TRUE.equals(body.get("active")));
        userRepository.save(u);
        return ResponseEntity.ok(ApiResponse.ok("User updated", toDto(u)));
    }

    @PutMapping("/{id}/roles")
    public ResponseEntity<ApiResponse<Map<String, Object>>> roles(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        User u = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Object raw = body.get("roles");
        if (!(raw instanceof List<?> list)) throw new BadRequestException("roles must be a list");
        Set<String> names = list.stream().map(String::valueOf).collect(Collectors.toSet());
        u.setRoles(resolveRoles(names));
        userRepository.save(u);
        return ResponseEntity.ok(ApiResponse.ok("Roles updated", toDto(u)));
    }

    @GetMapping("/roles")
    public ResponseEntity<ApiResponse<List<Role>>> roles() {
        return ResponseEntity.ok(ApiResponse.ok(roleRepository.findAll()));
    }

    private Set<Role> resolveRoles(Set<String> names) {
        if (names == null || names.isEmpty()) throw new BadRequestException("At least one role is required");
        Set<Role> roles = new HashSet<>();
        for (String name : names) {
            roles.add(roleRepository.findByName(name.toUpperCase()).orElseThrow(() -> new BadRequestException("Unknown role: " + name)));
        }
        return roles;
    }

    private Map<String, Object> toDto(User u) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", u.getId());
        m.put("email", u.getEmail());
        m.put("fullName", u.getFullName());
        m.put("phone", u.getPhone());
        m.put("active", u.isActive());
        m.put("mustChangePassword", u.isMustChangePassword());
        m.put("roles", u.getRoles().stream().map(Role::getName).collect(Collectors.toSet()));
        m.put("createdAt", u.getCreatedAt());
        return m;
    }
}
