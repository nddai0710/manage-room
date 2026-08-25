package daijava.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "tbl_tenant")
public class Tenant extends AbstractEntity<Long> implements Serializable {

    @Column(name = "full_name", nullable = false, length = 255)
    private String fullName;

    @Column(name = "phone", length = 15)
    private String phone;

    @Column(name = "email", length = 255)
    private String email;

    @Column(name = "id_number", unique = true, length = 20)
    private String idNumber;        // CMND/CCCD — unique vì mỗi người có 1

    @Column(name = "id_issued_date")
    @Temporal(TemporalType.DATE)
    private Date idIssuedDate;      // Ngày cấp CMND/CCCD

    @Column(name = "id_issued_place", length = 255)
    private String idIssuedPlace;   // Nơi cấp

    @Column(name = "permanent_address", columnDefinition = "TEXT")
    private String permanentAddress; // Địa chỉ thường trú

    @Column(name = "date_of_birth")
    @Temporal(TemporalType.DATE)
    private Date dateOfBirth;

    @Column(name = "is_active")
    private boolean active = true;  // false = đã rời đi, không thuê nữa

    // Các hợp đồng đã/đang có của khách này
    @OneToMany(mappedBy = "tenant", fetch = FetchType.LAZY)
    private List<Contract> contracts;
}
