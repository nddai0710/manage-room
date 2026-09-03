package daijava.service;

import daijava.controller.request.InvoiceCreationRequest;
import daijava.controller.response.InvoiceResponse;

import java.util.List;

public interface InvoiceService {
    InvoiceResponse findById(Long id);
    Long create(InvoiceCreationRequest request);       // Tạo hóa đơn mới
    void recordPayment(Long invoiceId, java.math.BigDecimal amount,
                       vn.daijava.common.PaymentMethod method, String notes);
    List<InvoiceResponse> findByContractId(Long contractId);
    List<InvoiceResponse> findUnpaidByBuilding(Long buildingId);
}
