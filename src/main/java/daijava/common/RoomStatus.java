package daijava.common;

public enum RoomStatus {
    AVAILABLE,    // Phòng trống, có thể cho thuê
    OCCUPIED,     // Đang có người thuê
    MAINTENANCE,  // Đang bảo trì/sửa chữa
    INACTIVE      // Ngừng hoạt động (không dùng nữa)
}
