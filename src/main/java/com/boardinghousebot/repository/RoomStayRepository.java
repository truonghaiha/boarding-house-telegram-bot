package com.boardinghousebot.repository;

import com.boardinghousebot.domain.room.RoomStay;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/**
 * Truy vấn các khoảng cư trú và khoảng đang mở để kiểm tra tình trạng thuê và quyền xem lịch sử.
 */
public interface RoomStayRepository extends JpaRepository<RoomStay, Long> {
    List<RoomStay> findByMemberTelegramIdAndRoomId(Long telegramId, Long roomId);
    List<RoomStay> findByMemberTelegramIdAndLeftAtIsNull(Long telegramId);
    boolean existsByMemberTelegramIdAndJoinedAtLessThanEqual(Long telegramId, java.time.LocalDateTime time);
}
