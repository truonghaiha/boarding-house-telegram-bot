package com.boardinghousebot.util;

import org.telegram.telegrambots.meta.api.objects.Update;

/** Extracts message and callback data consistently across command handlers. */
public final class TelegramUpdateUtil {

    private TelegramUpdateUtil() {
    }

    // Lấy chat từ tin nhắn thường hoặc tin nhắn chứa nút callback.
    // Trả null khi update không có nguồn chat phù hợp để tầng gọi bỏ qua an toàn.
    public static Long extractChatId(Update update) {
        if (update.hasMessage()) return update.getMessage().getChatId();
        if (update.hasCallbackQuery() && update.getCallbackQuery().getMessage() != null) {
            return update.getCallbackQuery().getMessage().getChatId();
        }
        return null;
    }

    // Ưu tiên text của tin nhắn nhập tay, còn callback lấy data gắn trên nút.
    // Nhờ cùng kiểu kết quả, handler có thể dùng chung đường định tuyến lệnh và thao tác nút.
    public static String extractText(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            return update.getMessage().getText();
        }
        if (update.hasCallbackQuery()) {
            return update.getCallbackQuery().getData();
        }
        return null;
    }
}
