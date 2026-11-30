package com.boardinghousebot.bot.command;

import com.boardinghousebot.domain.user.User;
import org.telegram.telegrambots.meta.api.objects.Update;

/**
 * Giao diện chung của mẫu Command: mỗi handler cung cấp tên lệnh và cách xử lý update tương ứng.
 */
public interface CommandHandler {

    String getCommand();

    void handle(Update update, User user, BotMessageSender messageSender);
}
