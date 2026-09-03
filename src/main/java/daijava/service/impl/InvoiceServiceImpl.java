package daijava.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import daijava.common.InvoiceStatus;
import daijava.common.PaymentMethod;
import daijava.controller.request.InvoiceCreationRequest;
import daijava.controller.response.InvoiceResponse;
import daijava.exception.*;
import daijava.model.*;
import daijava.repository.*;
import vn.daijava.service.InvoiceService;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "INVOICE-SERVICE")
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final ContractRepository contractRepository;
    private final PaymentRepository paymentRepository;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(InvoiceCreationRequest req) {
        log.info("Creating invoice for contract {} - {}/{}", req.getContractId(),
                req.getBillingMonth(), req.getBillingYear());

        // 1. Tìm hợp đồng
        Contract contract = contractRepository.findById(req.getContractId())
                .orElseThrow(() -> new ResourceNotFoundException("Contract not found"));

        // 2. Kiểm tra hóa đơn tháng này chưa tạo (tránh tạo trùng)
        invoiceRepository.findByContractIdAndBillingMonthAndBillingYear(
                        req.getContractId(), req.getBillingMonth(), req.getBillingYear())
                .ifPresent(i -> {
                    throw new InvalidDataException(
                            "Invoice already exists for " + req.getBillingMonth() + "/" + req.getBillingYear());
                });

        // 3. Tính toán các khoản tiền
        Invoice invoice = new Invoice();
        invoice.setContract(contract);
        invoice.setBillingMonth(req.getBillingMonth());
        invoice.setBillingYear(req.getBillingYear());

        // Tiền phòng = lấy từ hợp đồng (đã cố định)
        BigDecimal roomAmount = contract.getMonthlyRent();
        invoice.setRoomAmount(roomAmount);

        // Tiền điện: (chỉ số mới - chỉ số cũ) × đơn giá
        double electricUsage = req.getElectricNewIndex() - req.getElectricOldIndex();
        if (electricUsage < 0) throw new InvalidDataException("Electric new index must be >= old index");

        invoice.setElectricOldIndex(req.getElectricOldIndex());
        invoice.setElectricNewIndex(req.getElectricNewIndex());
        invoice.setElectricUsage(electricUsage);
        invoice.setElectricPrice(contract.getElectricPrice());
        BigDecimal electricAmount = contract.getElectricPrice()
                .multiply(BigDecimal.valueOf(electricUsage));
        invoice.setElectricAmount(electricAmount);

        // Tiền nước: tương tự điện
        double waterUsage = req.getWaterNewIndex() - req.getWaterOldIndex();
        if (waterUsage < 0) throw new InvalidDataException("Water new index must be >= old index");

        invoice.setWaterOldIndex(req.getWaterOldIndex());
        invoice.setWaterNewIndex(req.getWaterNewIndex());
        invoice.setWaterUsage(waterUsage);
        invoice.setWaterPrice(contract.getWaterPrice());
        BigDecimal waterAmount = contract.getWaterPrice()
                .multiply(BigDecimal.valueOf(waterUsage));
        invoice.setWaterAmount(waterAmount);

        // Phí cố định (lấy từ hợp đồng)
        invoice.setGarbageAmount(contract.getGarbageFee());
        invoice.setWifiAmount(contract.getWifiFee() != null ? contract.getWifiFee() : BigDecimal.ZERO);

        // Khoản khác (nếu có)
        BigDecimal otherAmount = req.getOtherAmount() != null ? req.getOtherAmount() : BigDecimal.ZERO;
        invoice.setOtherAmount(otherAmount);
        invoice.setOtherDescription(req.getOtherDescription());

        // Tổng cộng
        BigDecimal total = roomAmount
                .add(electricAmount)
                .add(waterAmount)
                .add(contract.getGarbageFee())
                .add(invoice.getWifiAmount())
                .add(otherAmount);
        invoice.setTotalAmount(total);

        // Hạn thanh toán = ngày 10 của tháng sau
        invoice.setDueDate(getDueDate(req.getBillingMonth(), req.getBillingYear()));
        invoice.setStatus(InvoiceStatus.UNPAID);
        invoice.setNotes(req.getNotes());

        Invoice saved = invoiceRepository.save(invoice);
        log.info("Invoice created: id={}, total={}", saved.getId(), total);
        return saved.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recordPayment(Long invoiceId, BigDecimal amount, PaymentMethod method, String notes) {
        log.info("Recording payment {} for invoice {}", amount, invoiceId);

        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found"));

        if (invoice.getStatus() == InvoiceStatus.PAID) {
            throw new InvalidDataException("Invoice is already fully paid");
        }

        // Tạo bản ghi thanh toán
        Payment payment = new Payment();
        payment.setInvoice(invoice);
        payment.setAmount(amount);
        payment.setPaymentDate(new Date());
        payment.setPaymentMethod(method);
        payment.setNotes(notes);
        paymentRepository.save(payment);

        // Cập nhật trạng thái hóa đơn
        BigDecimal totalPaid = paymentRepository.getTotalPaidByInvoiceId(invoiceId);
        if (totalPaid.compareTo(invoice.getTotalAmount()) >= 0) {
            invoice.setStatus(InvoiceStatus.PAID);
        } else {
            invoice.setStatus(InvoiceStatus.PARTIALLY_PAID);
        }
        invoiceRepository.save(invoice);

        log.info("Payment recorded. Invoice {} status: {}", invoiceId, invoice.getStatus());
    }

    // Tính ngày hết hạn = ngày 10 tháng kế tiếp
    private Date getDueDate(int month, int year) {
        Calendar cal = Calendar.getInstance();
        if (month == 12) {
            cal.set(year + 1, Calendar.JANUARY, 10);
        } else {
            cal.set(year, month, 10); // month trong Calendar bắt đầu từ 0
        }
        return cal.getTime();
    }

    // ... các method khác
}
