package daijava.controller.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.math.BigDecimal;

@Getter @Setter @ToString
public class RoomCreationRequest implements Serializable {

    @NotNull(message = "buildingId must not be null")
    private Long buildingId;

    @NotBlank(message = "roomNumber must not be blank")
    private String roomNumber;

    private Integer floor;
    private Double area;

    @NotNull(message = "monthlyRent must not be null")
    @Min(value = 0, message = "monthlyRent must be >= 0")
    private BigDecimal monthlyRent;

    private Integer maxOccupants;
    private String description;
}
