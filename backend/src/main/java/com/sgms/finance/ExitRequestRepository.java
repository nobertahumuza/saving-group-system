package com.sgms.finance;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ExitRequestRepository extends JpaRepository<ExitRequest, Long> {
    List<ExitRequest> findByMemberIdOrderByCreatedAtDesc(Long memberId);
    List<ExitRequest> findByStatusOrderByCreatedAtDesc(String status);
}
