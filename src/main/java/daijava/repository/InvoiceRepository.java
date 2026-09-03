package daijava.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import daijava.common.InvoiceStatus;
import daijava.model.Invoice;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    // Tìm hóa đơn theo hợp đồng + tháng + năm (để tránh tạo trùng)
    Optional<Invoice> findByContractIdAndBillingMonthAndBillingYear(
            Long contractId, Integer month, Integer year);

    // Tất cả hóa đơn của 1 hợp đồng
    List<Invoice> findByContractIdOrderByBillingYearDescBillingMonthDesc(Long contractId);

    // Hóa đơn chưa thanh toán của 1 dãy trọ (báo nợ)
    @Query("SELECT i FROM Invoice i WHERE i.contract.room.building.id = :buildingId " +
            "AND i.status != 'PAID' ORDER BY i.dueDate ASC")
    List<Invoice> findUnpaidByBuildingId(@Param("buildingId") Long buildingId);

    // Tổng doanh thu theo tháng/năm của 1 dãy trọ (báo cáo)
    @Query("SELECT SUM(p.amount) FROM Payment p " +
            "WHERE p.invoice.contract.room.building.id = :buildingId " +
            "AND MONTH(p.paymentDate) = :month AND YEAR(p.paymentDate) = :year")
    BigDecimal getTotalRevenueByMonthAndBuilding(@Param("buildingId") Long buildingId,
                                                 @Param("month") int month,
                                                 @Param("year") int year);
}
