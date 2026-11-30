package com.boardinghousebot.observer;
import com.boardinghousebot.service.TelegramNotificationService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
/**
 * Chỉ gửi thông báo kỳ điện nước qua Telegram sau khi giao dịch nghiệp vụ commit thành công.
 */
@Component
public class UtilityCycleMessageObserver {
    private final TelegramNotificationService telegram;
    public UtilityCycleMessageObserver(TelegramNotificationService telegram) { this.telegram=telegram; }
    // TransactionalEventListener mặc định chạy ở AFTER_COMMIT.
    // Chỉ chuyển nội dung đã chuẩn bị sang dịch vụ gửi Telegram khi giao dịch chốt kỳ thành công.
    @TransactionalEventListener
    public void send(UtilityCycleMessage event) { telegram.sendNotification(event.telegramId(),event.message()); }
}
