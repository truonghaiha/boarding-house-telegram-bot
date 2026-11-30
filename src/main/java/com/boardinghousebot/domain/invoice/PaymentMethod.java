package com.boardinghousebot.domain.invoice;

/**
 * Các phương thức lưu trong khoản thanh toán; UNSPECIFIED biểu diễn trường hợp không chỉ định.
 */
public enum PaymentMethod {
    CASH("Tiền mặt", "💵"),
    BANK_TRANSFER("Chuyển khoản", "💳"),
    UNSPECIFIED("Không chỉ định", "💰");

    private final String displayName;
    private final String icon;

    PaymentMethod(String displayName, String icon) {
        this.displayName = displayName;
        this.icon = icon;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getIcon() {
        return icon;
    }
}
