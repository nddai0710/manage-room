package daijava.controller.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.math.BigDecimal;

@Getter @Setter @ToString
public class InvoiceCreationRequest implements Serializable {

    @NotNull(message = "contractId must not be null")
    private Long contractId;

    @NotNull
    @Min(value = 1) @Max(value = 12)
    private Integer billingMonth;

    @NotNull
    @Min(value = 2020)
    private Integer billingYear;

    @NotNull
    @Min(value = 0)
    private Double electricOldIndex;    // Chỉ số điện kỳ trước

    @NotNull
    @Min(value = 0)
    private Double electricNewIndex;    // Chỉ số điện kỳ này

    @NotNull
    @Min(value = 0)
    private Double waterOldIndex;

    @NotNull
    @Min(value = 0)
    private Double waterNewIndex;

    private BigDecimal otherAmount;     // Khoản phát sinh (tùy chọn)
    private String otherDescription;
    private String notes;
}
