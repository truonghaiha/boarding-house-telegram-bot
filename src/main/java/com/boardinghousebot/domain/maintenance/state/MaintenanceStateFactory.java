package com.boardinghousebot.domain.maintenance.state;

import com.boardinghousebot.domain.maintenance.MaintenanceStatus;

/**
 * Chọn đối tượng State tương ứng trạng thái hiện tại của yêu cầu bảo trì.
 */
public class MaintenanceStateFactory {

    // Ánh xạ enum hiện tại sang đối tượng State chịu trách nhiệm quy tắc chuyển tiếp.
    // Trạng thái null được coi như PENDING, giữ đường xử lý mặc định cho yêu cầu chưa xác định trạng thái.
    public static MaintenanceState getState(MaintenanceStatus status) {
        if (status == null) {
            return new PendingState();
        }
        return switch (status) {
            case PENDING -> new PendingState();
            case IN_PROGRESS -> new InProgressState();
            case RESOLVED -> new ResolvedState();
        };
    }
}
