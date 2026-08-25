package daijava.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.*;

@Getter
@Setter
@Entity
@Table(name = "tbl_building")
public class Building extends AbstractEntity<Long> implements Serializable {

    @Column(name = "name", nullable = false, length = 255)
    private String name;           // Tên dãy trọ: "Dãy A", "Nhà trọ Minh Đức"...

    @Column(name = "address", length = 500)
    private String address;        // Địa chỉ đầy đủ

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;    // Mô tả thêm

    @Column(name = "is_active")
    private boolean active = true;

    // Người quản lý dãy trọ này (MANAGER role)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id")
    private UserEntity manager;

    // Danh sách phòng trong tòa nhà này
    @OneToMany(mappedBy = "building", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Room> rooms = new ArrayList<>();
}
