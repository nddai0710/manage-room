package daijava.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import daijava.common.RoomStatus;
import daijava.model.Room;
import java.util.List;
public interface RoomRepository extends JpaRepository<Room, Long> {
    // Tất cả phòng của 1 dãy trọ
    List<Room> findByBuildingId(Long buildingId);
    // Phòng trống trong 1 dãy trọ
    List<Room> findByBuildingIdAndStatus(Long buildingId, RoomStatus status);
    // Tìm kiếm phòng (phân trang)
    @Query("SELECT r FROM Room r WHERE r.building.id = :buildingId " +
            "AND (:keyword IS NULL OR LOWER(r.roomNumber) LIKE :keyword)")
    Page<Room> searchRooms(@Param("buildingId") Long buildingId,
                           @Param("keyword") String keyword,
                           Pageable pageable);
    // Kiểm tra phòng đã có hợp đồng active chưa (tránh tạo 2 HĐ 1 phòng)
    @Query("SELECT COUNT(c) > 0 FROM Contract c WHERE c.room.id = :roomId AND c.status = 'ACTIVE'")
    boolean hasActiveContract(@Param("roomId") Long roomId);
    // Đếm phòng trống/đang thuê trong 1 dãy (để báo cáo)
    long countByBuildingIdAndStatus(Long buildingId, RoomStatus status);
}