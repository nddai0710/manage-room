package daijava.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import daijava.common.PaymentMethod;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
@Entity
@Table(name = "tbl_payment")
public class Payment extends AbstractEntity<Long> implements Serializable {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id", nullable = false)
    private Invoice invoice;            // Hóa đơn nào được thanh toán

    @Column(name = "amount", nullable = false, precision = 15, scale = 0)
    private BigDecimal amount;          // Số tiền thanh toán lần này

    @Column(name = "payment_date", nullable = false)
    @Temporal(TemporalType.DATE)
    private Date paymentDate;           // Ngày thanh toán thực tế

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", length = 50)
    private PaymentMethod paymentMethod = PaymentMethod.CASH;

    @Column(name = "reference_number", length = 100)
    private String referenceNumber;     // Mã giao dịch ngân hàng/MoMo (nếu có)

    @Column(name = "notes", length = 500)
    private String notes;               // Ghi chú ("đã nhận tiền mặt từ anh A")

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "collected_by")
    private UserEntity collectedBy;     // Ai là người thu tiền (Manager/Staff)
}
