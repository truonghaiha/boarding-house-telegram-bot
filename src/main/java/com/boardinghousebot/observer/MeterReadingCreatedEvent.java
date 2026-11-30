package com.boardinghousebot.observer;

import com.boardinghousebot.domain.meter.MeterReading;

/**
 * Mang bản ghi điện nước theo tháng vừa tạo đến bộ xử lý thông báo.
 */
public class MeterReadingCreatedEvent {
    private final MeterReading reading;

    public MeterReadingCreatedEvent(MeterReading reading) {
        this.reading = reading;
    }

    public MeterReading getReading() {
        return reading;
    }
}
