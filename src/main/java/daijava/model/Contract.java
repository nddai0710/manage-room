package daijava.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import daijava.common.ContractStatus;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "tbl_contract")
public class Contract extends AbstractEntity<Long> implements Serializable {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;              // Phòng được thuê

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;          // Khách thuê chính ký hợp đồng

    @Column(name = "start_date", nullable = false)
    @Temporal(TemporalType.DATE)
    private Date startDate;         // Ngày bắt đầu thuê

    @Column(name = "end_date", nullable = false)
    @Temporal(TemporalType.DATE)
    private Date endDate;           // Ngày kết thúc hợp đồng (dự kiến)

    @Column(name = "monthly_rent", nullable = false, precision = 15, scale = 0)
    private BigDecimal monthlyRent; // Giá thuê cố định ghi trong hợp đồng
    // Lý do lưu ở đây: giá phòng có thể thay đổi sau, nhưng giá HĐ đã ký thì không đổi

    @Column(name = "deposit", precision = 15, scale = 0)
    private BigDecimal deposit;     // Tiền cọc (thường = 1-2 tháng tiền thuê)

    @Column(name = "deposit_returned")
    private boolean depositReturned = false; // Đã hoàn cọc chưa

    @Column(name = "deposit_returned_date")
    @Temporal(TemporalType.DATE)
    private Date depositReturnedDate;

    // Đơn giá điện/nước ghi trong hợp đồng (có thể khác nhau giữa các HĐ)
    @Column(name = "electric_price", precision = 10, scale = 0)
    private BigDecimal electricPrice;   // VND/kWh

    @Column(name = "water_price", precision = 10, scale = 0)
    private BigDecimal waterPrice;      // VND/m3

    @Column(name = "garbage_fee", precision = 10, scale = 0)
    private BigDecimal garbageFee;      // Tiền rác cố định/tháng

    @Column(name = "wifi_fee", precision = 10, scale = 0)
    private BigDecimal wifiFee;         // Tiền wifi cố định/tháng (0 nếu không có)

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private ContractStatus status = ContractStatus.ACTIVE;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;               // Ghi chú thêm trong hợp đồng

    // Danh sách hóa đơn của hợp đồng này
    @OneToMany(mappedBy = "contract", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Invoice> invoices;
}
