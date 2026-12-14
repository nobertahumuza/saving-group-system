package com.sgms.common;

import com.sgms.member.Member;
import com.sgms.member.MemberRepository;
import com.sgms.user.User;
import com.sgms.user.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserService {
    private final UserRepository userRepository;
    private final MemberRepository memberRepository;

    public CurrentUserService(UserRepository userRepository, MemberRepository memberRepository) {
        this.userRepository = userRepository;
        this.memberRepository = memberRepository;
    }

    public User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) throw new BadRequestException("Unauthenticated");
        return userRepository.findByEmail(auth.getName()).orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public Member getCurrentMember() {
        User user = getCurrentUser();
        return memberRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Member profile not found for current user"));
    }

    public boolean hasRole(String role) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return false;
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_" + role));
    }

    public boolean isAdminOrTreasurerOrChairpersonOrSecretary() {
        return hasRole("ADMINISTRATOR") || hasRole("TREASURER") || hasRole("CHAIRPERSON") || hasRole("SECRETARY");
    }
}
