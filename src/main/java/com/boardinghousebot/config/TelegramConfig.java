package com.boardinghousebot.config;

import lombok.Getter;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * Đọc cấu hình kết nối bot và kiểm tra Telegram ID của ADMIN được chỉ định.
 */
@Configuration
@Getter
@Setter
public class TelegramConfig {

    private static final Logger log = LoggerFactory.getLogger(TelegramConfig.class);

    @Value("${telegram.bot.username:}")
    private String botUsername;

    @Value("${telegram.bot.token:}")
    private String botToken;

    @Value("${telegram.admin-id:}")
    private String adminId;

    // Chỉ chấp nhận Telegram ID dạng số nguyên dương trong giới hạn Long.
    // Cấu hình thiếu, sai định dạng hoặc tràn số gây lỗi rõ ràng trước khi tiếp tục đồng bộ quyền.
    public Long getRequiredAdminTelegramId() {
        String value = adminId == null ? "" : adminId.trim();
        if (value.matches("[1-9][0-9]*")) {
            try {
                return Long.valueOf(value);
            } catch (NumberFormatException ignored) {
                // Treat overflow as invalid configuration as well.
            }
        }
        throw new IllegalStateException("TELEGRAM_ADMIN_ID phải là một Telegram ID nguyên dương hợp lệ. Kiểm tra .env rồi khởi động lại bot.");
    }

    public boolean isConfiguredAdmin(Long telegramId) {
        return getRequiredAdminTelegramId().equals(telegramId);
    }

    // Ghi tình trạng cấu hình bot phục vụ kiểm tra khởi động.
    // Đối với token chỉ ghi có hay chưa có, không đưa giá trị bí mật vào log.
    public void logConfigurationStatus() {
        log.info("Telegram Bot Configured - Username: {}, Admin ID: {}, Token Provided: {}",
                botUsername, adminId, (botToken != null && !botToken.isBlank()));
    }
}
