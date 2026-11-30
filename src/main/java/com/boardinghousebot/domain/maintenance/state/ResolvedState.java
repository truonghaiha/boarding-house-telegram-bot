package com.boardinghousebot.domain.maintenance.state;

import com.boardinghousebot.domain.maintenance.MaintenanceRequest;
import com.boardinghousebot.domain.maintenance.MaintenanceStatus;
import com.boardinghousebot.exception.BusinessException;

/**
 * Trạng thái kết thúc chặn mọi yêu cầu chuyển trạng thái tiếp theo.
 */
public class ResolvedState implements MaintenanceState {

    // RESOLVED là trạng thái cuối nên mọi yêu cầu đổi trạng thái đều bị từ chối.
    // Quy tắc nằm trong đối tượng State để service không phải tự liệt kê lại các chuyển đổi.
    @Override
    public void updateStatus(MaintenanceRequest request, MaintenanceStatus targetStatus, String landlordNote) {
        throw new BusinessException("Yêu cầu bảo trì đã được xử lý xong, không thể thay đổi trạng thái.");
    }
}
