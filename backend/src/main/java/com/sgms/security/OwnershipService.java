package com.sgms.security;

import com.sgms.member.MemberRepository;
import com.sgms.user.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service("ownershipService")
public class OwnershipService {
    private final MemberRepository memberRepository;
    private final UserRepository userRepository;

    public OwnershipService(MemberRepository memberRepository, UserRepository userRepository) {
        this.memberRepository = memberRepository;
        this.userRepository = userRepository;
    }

    public boolean isOwnMember(Long memberId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) return false;
        return userRepository.findByEmail(auth.getName())
                .flatMap(u -> memberRepository.findByUserId(u.getId()))
                .map(m -> m.getId().equals(memberId))
                .orElse(false);
    }
}
