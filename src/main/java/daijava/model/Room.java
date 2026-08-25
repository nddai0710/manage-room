package daijava.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import daijava.common.RoomStatus;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "tbl_room")
public class Room extends AbstractEntity<Long> implements Serializable {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "building_id", nullable = false)
    private Building building;      // Phòng này thuộc dãy trọ nào

    @Column(name = "room_number", nullable = false, length = 50)
    private String roomNumber;      // Số phòng: "101", "A01", "P1"...

    @Column(name = "floor")
    private Integer floor;          // Tầng (nếu có)

    @Column(name = "area")
    private Double area;            // Diện tích (m²)

    @Column(name = "monthly_rent", nullable = false, precision = 15, scale = 0)
    private BigDecimal monthlyRent; // Giá thuê cơ bản/tháng (VND)
    // ⚠️ Dùng BigDecimal cho tiền tệ, KHÔNG dùng double (tránh lỗi làm tròn số)

    @Column(name = "max_occupants")
    private Integer maxOccupants;   // Số người tối đa được ở

    @Enumerated(EnumType.STRING)    // Lưu dạng text "AVAILABLE" thay vì số 0,1,2
    @Column(name = "status", nullable = false, length = 50)
    private RoomStatus status = RoomStatus.AVAILABLE;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    // Hợp đồng đang hiệu lực của phòng này (có thể null nếu phòng trống)
    @OneToMany(mappedBy = "room", fetch = FetchType.LAZY)
    private List<Contract> contracts;
}
