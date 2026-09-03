package daijava.controller.response;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import daijava.common.RoomStatus;

import java.io.Serializable;
import java.math.BigDecimal;

@Getter @Setter @Builder
public class RoomResponse implements Serializable {
    private Long id;
    private String roomNumber;
    private Integer floor;
    private Double area;
    private BigDecimal monthlyRent;
    private Integer maxOccupants;
    private RoomStatus status;
    private String description;
    private Long buildingId;
    private String buildingName;  // Denormalize thêm tên tòa để FE khỏi query thêm
}
