package com.boardinghousebot.observer;
/**
 * Mang nội dung thay đổi đơn giá và Telegram ID người nhận đến bộ gửi sau commit.
 */
public record UtilityRateChangedEvent(Long telegramId, String message) {}
