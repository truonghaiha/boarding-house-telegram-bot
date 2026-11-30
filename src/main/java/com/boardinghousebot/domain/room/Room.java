package com.boardinghousebot.domain.room;

import com.boardinghousebot.domain.user.User;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Thông tin niêm yết của phòng và sức chứa; tiền thuê, tiền cọc thỏa thuận được lưu riêng trong hợp đồng.
 */
@Entity
@Table(name = "rooms")
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "room_number", nullable = false, unique = true)
    private String roomNumber;

    @Column(name = "monthly_rent", nullable = false, precision = 12, scale = 2)
    private BigDecimal monthlyRent;

    @Column(name = "area", precision = 10, scale = 2)
    private BigDecimal area;

    @Column(name = "required_deposit", precision = 12, scale = 2)
    private BigDecimal requiredDeposit;

    public BigDecimal getArea() { return area; }
    public void setArea(BigDecimal area) { this.area = area; }
    public BigDecimal getRequiredDeposit() { return requiredDeposit; }
    public void setRequiredDeposit(BigDecimal requiredDeposit) { this.requiredDeposit = requiredDeposit; }

    @Column(name = "max_occupants", nullable = false)
    private Integer maxOccupants;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private RoomStatus status;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "room", fetch = FetchType.LAZY)
    private List<User> tenants = new ArrayList<>();

    public Room() {
    }

    public Room(String roomNumber, BigDecimal monthlyRent, Integer maxOccupants, String description) {
        this.roomNumber = roomNumber;
        this.monthlyRent = monthlyRent;
        this.maxOccupants = maxOccupants;
        this.description = description;
        this.status = RoomStatus.AVAILABLE;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.status == null) {
            this.status = RoomStatus.AVAILABLE;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public BigDecimal getMonthlyRent() {
        return monthlyRent;
    }

    public void setMonthlyRent(BigDecimal monthlyRent) {
        this.monthlyRent = monthlyRent;
    }

    public Integer getMaxOccupants() {
        return maxOccupants;
    }

    public void setMaxOccupants(Integer maxOccupants) {
        this.maxOccupants = maxOccupants;
    }

    public RoomStatus getStatus() {
        return status;
    }

    public void setStatus(RoomStatus status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<User> getTenants() {
        return tenants;
    }

    public void setTenants(List<User> tenants) {
        this.tenants = tenants;
    }

    // So sánh trực tiếp số người hiện tại với maxOccupants để xác định phòng đã đầy.
    // Trạng thái OCCUPIED không tự có nghĩa đã hết chỗ vì phòng có thể cho nhiều người ở.
    public boolean isFull(int currentOccupants) {
        return currentOccupants >= maxOccupants;
    }

    // So sánh trực tiếp số người hiện tại với maxOccupants để xác định phòng đã đầy.
    // Trạng thái OCCUPIED không tự có nghĩa đã hết chỗ vì phòng có thể cho nhiều người ở.
    public boolean isFull(long currentOccupants) {
        return currentOccupants >= maxOccupants;
    }

    // Trả về kết quả số người hiện tại còn nhỏ hơn maxOccupants của phòng.
    // Phương thức chỉ so sánh số lượng; việc kiểm tra sức chứa hợp lệ nằm ở luồng nghiệp vụ gọi.
    public boolean hasAvailableCapacity(int currentOccupants) {
        return currentOccupants < maxOccupants;
    }

    // Trả về kết quả số người hiện tại còn nhỏ hơn maxOccupants của phòng.
    // Phương thức chỉ so sánh số lượng; việc kiểm tra sức chứa hợp lệ nằm ở luồng nghiệp vụ gọi.
    public boolean hasAvailableCapacity(long currentOccupants) {
        return currentOccupants < maxOccupants;
    }
}
