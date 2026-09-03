package daijava.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import daijava.common.PaymentMethod;
import daijava.controller.request.InvoiceCreationRequest;
import daijava.controller.response.ApiResponse;
import daijava.service.InvoiceService;

import java.math.BigDecimal;

@RestController
@RequestMapping("/invoice")
@Tag(name = "Invoice Controller")
@RequiredArgsConstructor
@Slf4j(topic = "INVOICE-CONTROLLER")
@Validated
public class InvoiceController {

    private final InvoiceService invoiceService;

    @Operation(summary = "Create monthly invoice")
    @PostMapping("/add")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER')")
    public ApiResponse createInvoice(@RequestBody @Valid InvoiceCreationRequest request) {
        log.info("Creating invoice for contract {}", request.getContractId());
        return ApiResponse.builder()
                .status(HttpStatus.CREATED.value())
                .message("invoice created successfully")
                .data(invoiceService.create(request))
                .build();
    }

    @Operation(summary = "Get invoice detail")
    @GetMapping("/{invoiceId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER')")
    public ApiResponse getDetail(@PathVariable Long invoiceId) {
        return ApiResponse.builder()
                .status(HttpStatus.OK.value())
                .message("invoice detail")
                .data(invoiceService.findById(invoiceId))
                .build();
    }

    @Operation(summary = "Record payment for invoice")
    @PostMapping("/{invoiceId}/pay")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER')")
    public ApiResponse recordPayment(
            @PathVariable Long invoiceId,
            @RequestParam @DecimalMin("1") BigDecimal amount,
            @RequestParam(defaultValue = "CASH") PaymentMethod method,
            @RequestParam(required = false) String notes) {

        log.info("Recording payment {} for invoice {}", amount, invoiceId);
        invoiceService.recordPayment(invoiceId, amount, method, notes);
        return ApiResponse.builder()
                .status(HttpStatus.OK.value())
                .message("payment recorded successfully")
                .build();
    }

    @Operation(summary = "Get invoices by contract")
    @GetMapping("/contract/{contractId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER')")
    public ApiResponse getByContract(@PathVariable Long contractId) {
        return ApiResponse.builder()
                .status(HttpStatus.OK.value())
                .message("invoice list")
                .data(invoiceService.findByContractId(contractId))
                .build();
    }

    @Operation(summary = "Get unpaid invoices in a building")
    @GetMapping("/unpaid")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER')")
    public ApiResponse getUnpaid(@RequestParam Long buildingId) {
        return ApiResponse.builder()
                .status(HttpStatus.OK.value())
                .message("unpaid invoices")
                .data(invoiceService.findUnpaidByBuilding(buildingId))
                .build();
    }
}
