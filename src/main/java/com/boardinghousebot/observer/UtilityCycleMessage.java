package com.boardinghousebot.observer;
/**
 * Nội dung thông báo kỳ điện nước và Telegram ID người nhận để chuyển sang bước gửi sau commit.
 */
public record UtilityCycleMessage(Long telegramId,String message) {}
