package com.boardinghousebot.repository;

import com.boardinghousebot.domain.audit.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Truy vấn nhật ký mới nhất trước, dùng ID giảm dần để xác định thứ tự khi trùng thời điểm.
 */
@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findByTelegramIdOrderByCreatedAtDescIdDesc(Long telegramId);

    List<AuditLog> findAllByOrderByCreatedAtDescIdDesc();
}
