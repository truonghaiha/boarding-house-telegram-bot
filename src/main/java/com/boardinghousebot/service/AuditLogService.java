package com.boardinghousebot.service;

import com.boardinghousebot.domain.audit.AuditLog;
import com.boardinghousebot.repository.AuditLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Ghi và tra cứu nhật ký các thao tác của tài khoản trong hệ thống.
 */
@Service
public class AuditLogService {

    private static final Logger log = LoggerFactory.getLogger(AuditLogService.class);

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    // Lưu Telegram ID, mã hành động và mô tả vào nhật ký rồi trả bản ghi đã tạo.
    // Khi được gọi trong giao dịch nghiệp vụ, nhật ký tham gia cùng giao dịch đó.
    @Transactional
    public AuditLog logAction(Long telegramId, String action, String description) {
        AuditLog auditLog = new AuditLog(telegramId, action, description);
        AuditLog savedLog = auditLogRepository.save(auditLog);
        log.info("AUDIT LOG: [User: {}] - Action: {} - Description: {}", telegramId, action, description);
        return savedLog;
    }

    // Lấy nhật ký mới nhất trước, sắp tiếp theo ID giảm dần nếu trùng thời điểm.
    // Thứ tự ổn định giúp màn hình ADMIN phản ánh đúng bản ghi mới tạo.
    @Transactional(readOnly = true)
    public List<AuditLog> getAllLogs() {
        return auditLogRepository.findAllByOrderByCreatedAtDescIdDesc();
    }

    @Transactional(readOnly = true)
    public List<AuditLog> getLogsByTelegramId(Long telegramId) {
        return auditLogRepository.findByTelegramIdOrderByCreatedAtDescIdDesc(telegramId);
    }
}
