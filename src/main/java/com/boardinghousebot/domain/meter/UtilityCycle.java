package com.boardinghousebot.domain.meter;
import com.boardinghousebot.domain.contract.Contract;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.*;
/**
 * Kỳ điện nước của một hợp đồng, lưu số đầu, số cuối, đơn giá và trạng thái chốt kỳ.
 */
@Entity @Getter @Setter
@Table(name="utility_cycles", uniqueConstraints=@UniqueConstraint(columnNames={"contract_id","period_start","baseline"}))
public class UtilityCycle {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    // Phiên bản giúp Hibernate phát hiện cập nhật đồng thời và đối chiếu bản xem trước lúc xác nhận.
    @Version private Long version;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="contract_id",nullable=false) private Contract contract;
    // Hai mốc thực tế của kỳ dùng để tính mức tiêu thụ và xác định quyền xem lịch sử.
    @Column(name="period_start",nullable=false) private LocalDate periodStart;
    private LocalDate periodEnd;
    // Mốc dự kiến giữ riêng để ngày trả phòng sớm không làm thay đổi hạn thanh toán đã lên lịch.
    private LocalDate plannedEnd;
    // Ngày ghi chỉ số có thể khác plannedEnd khi chốt theo ngày thực tế hoặc trả phòng sớm.
    private LocalDate readingDate;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime finalizedAt;
    // Số ban đầu chỉ là mốc bàn giao để mở kỳ tiêu thụ đầu tiên, không tự phát sinh hóa đơn.
    @Column(nullable=false) private boolean baseline;
    @Column(nullable=false) private boolean finalized;
    @Column(nullable=false) private boolean checkout;
    // Cho biết chủ trọ đã xác nhận tiền phòng và ngày chốt khác lịch kỳ thông thường.
    @Column(nullable=false) private boolean adjusted;
    // Số đầu kỳ kế thừa từ số cuối kỳ trước; số cuối kỳ là chỉ số vừa nhập.
    @Column(precision=12,scale=2) private BigDecimal previousElectricity;
    @Column(precision=12,scale=2) private BigDecimal previousWater;
    @Column(precision=12,scale=2) private BigDecimal electricity;
    @Column(precision=12,scale=2) private BigDecimal water;
    // Đơn giá được chụp cho kỳ; thay đổi giá chung về sau không tính lại số tiền của kỳ đã mở.
    @Column(precision=12,scale=2) private BigDecimal electricityPrice;
    @Column(precision=12,scale=2) private BigDecimal waterPrice;
    @Column(precision=12,scale=2) private BigDecimal rent;
    // Chênh lệch chỉ số nhân với đơn giá đã lưu trên chính kỳ này.
    public BigDecimal electricityAmount() { return electricity.subtract(previousElectricity).multiply(electricityPrice); }
    public BigDecimal waterAmount() { return water.subtract(previousWater).multiply(waterPrice); }
    public String periodLabel() {
        var f = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return periodStart.format(f) + " – " + periodEnd.format(f);
    }
}
