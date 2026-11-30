package com.boardinghousebot.strategy;

import com.boardinghousebot.domain.meter.UtilityType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Chiến lược tính tiền nước bằng lượng m³ tiêu thụ nhân với đơn giá, sử dụng BigDecimal cho số thập phân.
 */
@Component
public class WaterPricingStrategy implements UtilityPricingStrategy {

    @Override
    public UtilityType getSupportedUtilityType() {
        return UtilityType.WATER;
    }

    // Tính phí bằng lượng nước tiêu thụ nhân đơn giá, giữ phần thập phân của số m³.
    // Dữ liệu thiếu hoặc âm trả về 0; phương thức không tự chọn hay cập nhật lịch sử đơn giá.
    @Override
    public BigDecimal calculateCharge(BigDecimal consumption, BigDecimal unitPrice) {
        if (consumption == null || unitPrice == null || consumption.compareTo(BigDecimal.ZERO) < 0 || unitPrice.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO;
        }
        return consumption.multiply(unitPrice);
    }
}
