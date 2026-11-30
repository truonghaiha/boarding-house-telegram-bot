package com.boardinghousebot.observer;

import com.boardinghousebot.domain.maintenance.MaintenanceRequest;

/**
 * Mang yêu cầu sự cố mới đến bộ xử lý thông báo cho chủ trọ.
 */
public class MaintenanceCreatedEvent {
    private final MaintenanceRequest request;

    public MaintenanceCreatedEvent(MaintenanceRequest request) {
        this.request = request;
    }

    public MaintenanceRequest getRequest() {
        return request;
    }
}
