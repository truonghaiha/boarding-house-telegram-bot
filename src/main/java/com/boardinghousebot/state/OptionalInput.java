package com.boardinghousebot.state;

import java.util.Optional;

/** Only existing optional fields can be skipped; preserve their established defaults. */
public final class OptionalInput {
    private OptionalInput() {}

    // Trả giá trị bỏ qua duy nhất cho bước mô tả phòng hiện được phép bỏ qua.
    // Bước bắt buộc trả Optional.empty để nút cũ không làm bỏ qua validation.
    public static Optional<String> skipValue(UserConversationState.Step step) {
        return switch (step) {
            case CREATE_ROOM_DESC -> Optional.of("/skip");
            default -> Optional.empty();
        };
    }
}
