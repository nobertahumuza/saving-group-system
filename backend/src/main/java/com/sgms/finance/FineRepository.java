package com.sgms.finance;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FineRepository extends JpaRepository<Fine, Long> {
    List<Fine> findByMemberIdOrderByIssuedAtDesc(Long memberId);
    List<Fine> findByStatusOrderByIssuedAtDesc(String status);
}
