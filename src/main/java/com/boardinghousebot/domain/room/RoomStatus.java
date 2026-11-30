package com.boardinghousebot.domain.room;

/**
 * Trạng thái phòng được lưu trong database; số chỗ còn lại được tính từ số người đang ở và sức chứa.
 */
public enum RoomStatus {
    AVAILABLE,
    OCCUPIED
}
