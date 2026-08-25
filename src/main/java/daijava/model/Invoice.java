package daijava.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import daijava.common.InvoiceStatus;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "tbl_invoice")
public class Invoice extends AbstractEntity<Long> implements Serializable {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_id", nullable = false)
    private Contract contract;

    // Kỳ thanh toán (tháng nào, năm nào)
    @Column(name = "billing_month", nullable = false)
    private Integer billingMonth;   // 1-12

    @Column(name = "billing_year", nullable = false)
    private Integer billingYear;    // 2024, 2025...

    // --- Tiền phòng ---
    @Column(name = "room_amount", precision = 15, scale = 0)
    private BigDecimal roomAmount;  // = monthlyRent trong contract

    // --- Tiền điện ---
    @Column(name = "electric_old_index")
    private Double electricOldIndex;    // Chỉ số điện kỳ trước (kWh)

    @Column(name = "electric_new_index")
    private Double electricNewIndex;    // Chỉ số điện kỳ này (kWh)

    @Column(name = "electric_usage")
    private Double electricUsage;       // = newIndex - oldIndex (tính sẵn cho tiện)

    @Column(name = "electric_price", precision = 10, scale = 0)
    private BigDecimal electricPrice;   // Đơn giá tại thời điểm lập hóa đơn

    @Column(name = "electric_amount", precision = 15, scale = 0)
    private BigDecimal electricAmount;  // = electricUsage × electricPrice

    // --- Tiền nước ---
    @Column(name = "water_old_index")
    private Double waterOldIndex;

    @Column(name = "water_new_index")
    private Double waterNewIndex;

    @Column(name = "water_usage")
    private Double waterUsage;

    @Column(name = "water_price", precision = 10, scale = 0)
    private BigDecimal waterPrice;

    @Column(name = "water_amount", precision = 15, scale = 0)
    private BigDecimal waterAmount;

    // --- Phí cố định ---
    @Column(name = "garbage_amount", precision = 10, scale = 0)
    private BigDecimal garbageAmount;   // Tiền rác

    @Column(name = "wifi_amount", precision = 10, scale = 0)
    private BigDecimal wifiAmount;      // Tiền wifi

    @Column(name = "other_amount", precision = 15, scale = 0)
    private BigDecimal otherAmount = BigDecimal.ZERO;  // Khoản phát sinh khác

    @Column(name = "other_description", length = 500)
    private String otherDescription;    // Ghi chú khoản khác

    // --- Tổng cộng ---
    @Column(name = "total_amount", nullable = false, precision = 15, scale = 0)
    private BigDecimal totalAmount;
    // totalAmount = roomAmount + electricAmount + waterAmount + garbageAmount + wifiAmount + otherAmount

    @Column(name = "due_date")
    @Temporal(TemporalType.DATE)
    private Date dueDate;               // Hạn thanh toán

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private InvoiceStatus status = InvoiceStatus.UNPAID;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    // Danh sách lần thanh toán cho hóa đơn này
    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Payment> payments;
}
