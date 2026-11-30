package com.boardinghousebot.domain.maintenance.state;

import com.boardinghousebot.domain.maintenance.MaintenanceRequest;
import com.boardinghousebot.domain.maintenance.MaintenanceStatus;

/**
 * Giao diện của mẫu State, giao quy tắc chuyển trạng thái cho từng trạng thái bảo trì cụ thể.
 */
public interface MaintenanceState {
    void updateStatus(MaintenanceRequest request, MaintenanceStatus targetStatus, String landlordNote);
}
