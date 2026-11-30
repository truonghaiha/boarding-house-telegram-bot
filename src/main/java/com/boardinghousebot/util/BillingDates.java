package com.boardinghousebot.util;
import java.time.*;
/**
 * Tính mốc kỳ thuê từ ngày bắt đầu gốc của hợp đồng, có xử lý tháng ngắn và năm nhuận.
 */
public final class BillingDates {
    private BillingDates() {}
    public static LocalDate today() { return LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh")); }
    // Tìm mốc thanh toán đầu tiên sau ngày đang xét bằng cách cộng tháng từ ngày gốc hợp đồng.
    // Ví dụ mốc 31/1 qua tháng 2 vẫn trở lại 31/3, không lấy ngày cuối tháng ngắn làm ngày gốc mới.
    public static LocalDate next(LocalDate anchor, LocalDate after) {
        if (anchor == null || after == null || after.isBefore(anchor)) throw new IllegalArgumentException("Invalid billing anchor");
        long months = java.time.temporal.ChronoUnit.MONTHS.between(YearMonth.from(anchor), YearMonth.from(after));
        LocalDate next = anchor.plusMonths(months);
        return next.isAfter(after) ? next : anchor.plusMonths(months + 1);
    }
    // Lấy ngày tương ứng của mốc gốc trong tháng cần tính.
    // Nếu tháng thiếu ngày đó thì giới hạn tại ngày cuối tháng, bao gồm xử lý năm nhuận.
    public static LocalDate due(LocalDate anchor, int month, int year) {
        YearMonth ym = YearMonth.of(year, month);
        return ym.atDay(Math.min(anchor.getDayOfMonth(), ym.lengthOfMonth()));
    }
}
