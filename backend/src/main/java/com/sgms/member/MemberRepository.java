package com.sgms.member;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {
    Optional<Member> findByMembershipNumber(String membershipNumber);
    Optional<Member> findByUserId(Long userId);
    boolean existsByMembershipNumber(String membershipNumber);

    @Query("SELECT COALESCE(MAX(m.id), 0) FROM Member m")
    long maxId();
}
