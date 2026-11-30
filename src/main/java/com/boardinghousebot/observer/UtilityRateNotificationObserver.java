package com.boardinghousebot.observer;
import com.boardinghousebot.service.TelegramNotificationService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
/**
 * Gửi thông báo thay đổi đơn giá qua Telegram sau khi giao dịch cập nhật giá commit thành công.
 */
@Component
public class UtilityRateNotificationObserver {
    private final TelegramNotificationService telegram;
    public UtilityRateNotificationObserver(TelegramNotificationService telegram) { this.telegram = telegram; }
    // Chờ giao dịch thay đổi đơn giá commit rồi mới gửi thông báo ra Telegram.
    // Nếu cập nhật giá rollback thì listener sau commit không thực hiện gửi.
    @TransactionalEventListener
    public void onChanged(UtilityRateChangedEvent event) {
        telegram.sendNotification(event.telegramId(), event.message());
    }
}
