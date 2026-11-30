package com.boardinghousebot.strategy;

import com.boardinghousebot.domain.meter.UtilityType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Chiến lược tính tiền điện bằng lượng kWh tiêu thụ nhân với đơn giá được cung cấp.
 */
@Component
public class ElectricityPricingStrategy implements UtilityPricingStrategy {

    @Override
    public UtilityType getSupportedUtilityType() {
        return UtilityType.ELECTRICITY;
    }

    // Tính phí bằng lượng điện tiêu thụ nhân đơn giá với BigDecimal.
    // Dữ liệu thiếu hoặc âm trả về 0; validation nghiệp vụ chặt chẽ hơn được thực hiện tại service gọi.
    @Override
    public BigDecimal calculateCharge(BigDecimal consumption, BigDecimal unitPrice) {
        if (consumption == null || unitPrice == null || consumption.compareTo(BigDecimal.ZERO) < 0 || unitPrice.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO;
        }
        return consumption.multiply(unitPrice);
    }
}
