package com.boardinghousebot.config;

import com.boardinghousebot.service.UserService;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

/** Reconcile persisted roles before the bot starts accepting Telegram updates. */
@Component
public class AdminRoleSynchronization {
    private final UserService userService;

    public AdminRoleSynchronization(UserService userService) {
        this.userService = userService;
    }

    // Gọi đồng bộ ADMIN trong giai đoạn khởi tạo bean.
    // BoardingHouseTelegramBot phụ thuộc bean này nên phải đồng bộ xong trước khi nhận update.
    @PostConstruct
    public void initialize() {
        userService.synchronizeConfiguredAdmin();
    }
}
