package com.boardinghousebot.state;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Lưu bước hội thoại theo Telegram ID trong bộ nhớ, tách dữ liệu nhập liệu khỏi bộ lọc điều hướng.
 */
@Service
public class ConversationStateService {

    // Khóa là Telegram ID; map đồng thời giữ các cuộc hội thoại độc lập khi nhiều người dùng bot.
    private final Map<Long, UserConversationState> stateMap = new ConcurrentHashMap<>();

    // Lấy trạng thái theo Telegram ID và khởi tạo Step.NONE khi chưa có.
    // Mỗi người có vùng dữ liệu hội thoại riêng trong bộ nhớ của ứng dụng.
    public UserConversationState getState(Long telegramId) {
        if (telegramId == null) {
            return new UserConversationState(UserConversationState.Step.NONE);
        }
        return stateMap.computeIfAbsent(telegramId, k -> new UserConversationState(UserConversationState.Step.NONE));
    }

    // Lưu trạng thái còn dữ liệu; trạng thái NONE không có dữ liệu thì bỏ khỏi map.
    // Cách lưu này vẫn giữ được các bộ lọc xem khi không còn bước wizard.
    public void setState(Long telegramId, UserConversationState state) {
        if (telegramId == null) return;
        if (state == null || (state.getStep() == UserConversationState.Step.NONE && state.getData().isEmpty())) {
            stateMap.remove(telegramId);
        } else {
            stateMap.put(telegramId, state);
        }
    }

    public void clearState(Long telegramId) {
        // Hủy cả bước wizard và dữ liệu nhập đang chờ của đúng người dùng.
        if (telegramId == null) return;
        stateMap.remove(telegramId);
    }

    /** Only view filters are restored on Back; wizard fields and steps are never replayed. */
    // Chụp riêng các khóa lọc hóa đơn và chỉ số để phục vụ điều hướng.
    // Không đưa trường nhập liệu hoặc bước wizard vào ngữ cảnh Quay lại.
    public Map<String, Object> navigationFilters(Long telegramId) {
        Map<String, Object> filters = new java.util.HashMap<>();
        getState(telegramId).getData().forEach((key, value) -> {
            if (key.startsWith("invoiceFilter") || key.startsWith("meterFilter")) filters.put(key, value);
        });
        return Map.copyOf(filters);
    }

    // Thay các khóa lọc bằng bản đã chụp của màn hình nguồn.
    // Chỉ phục hồi dữ liệu điều hướng, không thay Step để tiếp tục một luồng ghi dữ liệu cũ.
    public void restoreNavigationFilters(Long telegramId, Map<String, Object> filters) {
        UserConversationState state = getState(telegramId);
        state.getData().keySet().removeIf(key -> key.startsWith("invoiceFilter") || key.startsWith("meterFilter"));
        state.getData().putAll(filters);
        setState(telegramId, state);
    }
}
