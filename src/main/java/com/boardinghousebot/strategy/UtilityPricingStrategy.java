package com.boardinghousebot.strategy;

import com.boardinghousebot.domain.meter.UtilityType;

import java.math.BigDecimal;

/**
 * Giao diện mẫu Strategy để lựa chọn cách tính phí theo loại điện hoặc nước.
 */
public interface UtilityPricingStrategy {

    UtilityType getSupportedUtilityType();

    BigDecimal calculateCharge(BigDecimal consumption, BigDecimal unitPrice);
}
