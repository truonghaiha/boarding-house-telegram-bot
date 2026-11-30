package com.boardinghousebot.service;

import com.boardinghousebot.domain.notification.Notification;
import com.boardinghousebot.domain.notification.NotificationType;
import com.boardinghousebot.domain.user.User;
import com.boardinghousebot.exception.BusinessException;
import com.boardinghousebot.repository.NotificationRepository;
import com.boardinghousebot.repository.UserRepository;
import com.boardinghousebot.repository.ContractRepository;
import com.boardinghousebot.domain.contract.ContractStatus;
import com.boardinghousebot.domain.user.Role;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Quản lý hộp thư cá nhân, quyền đọc thông báo và điều kiện lưu hộp thư của người thuê.
 */
@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final ContractRepository contractRepository;

    public NotificationService(NotificationRepository notificationRepository, UserRepository userRepository, ContractRepository contractRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.contractRepository = contractRepository;
    }

    // Tạo thông báo cho người nhận; biến thể có tham chiếu liên kết đến bản ghi nghiệp vụ.
    // MEMBER không có hợp đồng ACTIVE của phòng sẽ không lưu hộp thư, việc gửi Telegram vẫn được xử lý riêng.
    @Transactional
    public Notification createNotification(Long recipientTelegramId, NotificationType type, String title, String message) {
        return createNotification(recipientTelegramId, type, title, message, null, null);
    }

    // Tạo thông báo cho người nhận; biến thể có tham chiếu liên kết đến bản ghi nghiệp vụ.
    // MEMBER không có hợp đồng ACTIVE của phòng sẽ không lưu hộp thư, việc gửi Telegram vẫn được xử lý riêng.
    @Transactional
    public Notification createNotification(Long recipientTelegramId, NotificationType type, String title, String message, String referenceType, Long referenceId) {
        User recipient = userRepository.findByTelegramId(recipientTelegramId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy người dùng nhận thông báo."));
        Notification notification = new Notification(recipient, type, title, message, referenceType, referenceId);
        // Delivery through Telegram is independent of storing a notification in the inbox.
        if (!canStoreNotifications(recipient)) return notification;
        Notification saved = notificationRepository.save(notification);
        log.info("Notification created for user {}: {} (ref: {}={})", recipientTelegramId, title, referenceType, referenceId);
        return saved;
    }

    @Transactional
    public void clearNotificationsForUser(Long telegramId) {
        notificationRepository.deleteByRecipientTelegramId(telegramId);
    }

    // ADMIN và LANDLORD có thể lưu hộp thư; MEMBER cần phòng đang có hợp đồng ACTIVE.
    // Người ở cùng cũng thỏa điều kiện theo hợp đồng của phòng, không bắt buộc đứng tên.
    private boolean canStoreNotifications(User recipient) {
        return recipient.getRole() != Role.MEMBER || recipient.getRoom() != null
                && contractRepository.existsByRoomIdAndStatus(recipient.getRoom().getId(), ContractStatus.ACTIVE);
    }

    // Dọn hộp thư của MEMBER không còn đủ điều kiện khi ứng dụng đã khởi động xong.
    // Việc dọn không thay đổi hợp đồng, hóa đơn hoặc các bản ghi lịch sử cư trú.
    @org.springframework.context.event.EventListener(org.springframework.boot.context.event.ApplicationReadyEvent.class)
    @Transactional
    public void clearInactiveTenantNotifications() {
        for (var member : userRepository.findByRoleWithRoom(Role.MEMBER)) {
            if (!canStoreNotifications(member)) notificationRepository.deleteByRecipientTelegramId(member.getTelegramId());
        }
    }

    @Transactional(readOnly = true)
    public List<Notification> getNotificationsForUser(Long telegramId) {
        return notificationRepository.findByRecipientTelegramIdOrderByCreatedAtDesc(telegramId);
    }

    @Transactional(readOnly = true)
    public List<Notification> getUnreadNotificationsForUser(Long telegramId) {
        return notificationRepository.findByRecipientTelegramIdAndIsReadFalseOrderByCreatedAtDesc(telegramId);
    }

    @Transactional(readOnly = true)
    public List<Notification> getReadNotificationsForUser(Long telegramId) {
        return notificationRepository.findByRecipientTelegramIdAndIsReadTrueOrderByCreatedAtDesc(telegramId);
    }

    // Đọc thông báo và đối chiếu Telegram ID của người nhận trước khi trả kết quả.
    // Dùng chung cho xem chi tiết và đánh dấu đọc để ngăn truy cập bằng ID của tài khoản khác.
    @Transactional(readOnly = true)
    public Notification getNotificationForUser(Long notificationId, Long telegramId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new BusinessException("Thông báo không còn tồn tại."));
        if (!notification.getRecipient().getTelegramId().equals(telegramId))
            throw new BusinessException("Bạn không có quyền xem thông báo này.");
        return notification;
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(Long telegramId) {
        // Bộ đếm chỉ lấy hộp thư của Telegram ID hiện tại để hiển thị huy hiệu menu.
        return notificationRepository.countByRecipientTelegramIdAndIsReadFalse(telegramId);
    }

    // Chỉ đánh dấu sau thao tác xác nhận đã đọc của đúng chủ hộp thư.
    // Mở màn hình chi tiết đơn thuần không gọi thao tác cập nhật này.
    @Transactional
    public void markAsRead(Long notificationId, Long telegramId) {
        Notification notification = getNotificationForUser(notificationId, telegramId);
        notification.setRead(true);
        notificationRepository.save(notification);
    }

    // Chỉ lấy các thông báo chưa đọc của Telegram ID hiện tại rồi cập nhật trạng thái.
    // Không thay đổi hộp thư của tài khoản khác dù dữ liệu điều hướng đến từ menu cũ.
    @Transactional
    public void markAllAsRead(Long telegramId) {
        List<Notification> unreadList = notificationRepository.findByRecipientTelegramIdAndIsReadFalseOrderByCreatedAtDesc(telegramId);
        for (Notification notification : unreadList) {
            notification.setRead(true);
        }
        notificationRepository.saveAll(unreadList);
    }

    @Transactional(readOnly = true)
    public boolean hasNotificationBeenSent(String referenceType, Long referenceId, NotificationType type) {
        return notificationRepository.existsByReferenceTypeAndReferenceIdAndType(referenceType, referenceId, type);
    }

    // Kiểm tra trùng theo người nhận, loại thông báo và tham chiếu nghiệp vụ.
    // Phạm vi theo từng người giúp một người đã nhận không ngăn gửi cho những người nhận còn lại.
    @Transactional(readOnly = true)
    public boolean hasNotificationBeenSentToUser(Long recipientTelegramId, String referenceType, Long referenceId, NotificationType type) {
        return notificationRepository.existsByRecipientTelegramIdAndReferenceTypeAndReferenceIdAndType(recipientTelegramId, referenceType, referenceId, type);
    }
}
