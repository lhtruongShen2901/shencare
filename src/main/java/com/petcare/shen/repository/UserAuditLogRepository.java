package com.petcare.shen.repository;
import com.petcare.shen.entity.UserAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UserAuditLogRepository extends JpaRepository<UserAuditLog, Integer> {
    List<UserAuditLog> findByTargetUserIdOrderByChangedAtDesc(Integer targetUserId);
}