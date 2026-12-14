package com.sgms.member;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MemberSlotRepository extends JpaRepository<MemberSlot, Long> {
    List<MemberSlot> findByMemberIdAndActiveTrue(Long memberId);
    List<MemberSlot> findByMemberId(Long memberId);
    int countByMemberIdAndActiveTrue(Long memberId);
}
