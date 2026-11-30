package com.boardinghousebot.domain.maintenance;

/**
 * Trạng thái sự cố; IN_PROGRESS được giữ để tương thích các bản ghi cũ.
 */
public enum MaintenanceStatus {
    PENDING("Cần xử lý", "⏳"),
    IN_PROGRESS("Cần xử lý", "⏳"), // Compatibility with existing records only.
    RESOLVED("Đã xử lý", "✅");

    private final String displayName;
    private final String icon;

    MaintenanceStatus(String displayName, String icon) {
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
