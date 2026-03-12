package uz.pdp.logitrack.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import uz.pdp.logitrack.enums.DeliveryStatus;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for {@link uz.pdp.logitrack.entity.DeliveryRoute}
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DeliveryRouteDTO implements Serializable {

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private DeliveryStatus status;

    private Long courierId;

    private Long vehicleId;

    private List<ShipmentDTO> shipments;
}