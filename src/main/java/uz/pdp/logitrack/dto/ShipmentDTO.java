package uz.pdp.logitrack.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import uz.pdp.logitrack.enums.ShipmentStatus;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * DTO for {@link uz.pdp.logitrack.entity.Shipment}
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ShipmentDTO implements Serializable {

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    private UUID trackingNumber;

    private String recipientAddress;

    private String recipientPhone;

    private Double weight;

    private ShipmentStatus status;

    private BigDecimal price;

    private Long senderId;

    private Long currentLocationId;

    private Long assignedCourierId;

    private Long tariffId;

    private Long deliveryRouteId;

    private List<ShipmentHistoryDTO> history;

    private boolean isPaid;

    private String paymentMethod;

    private LocalDateTime deliveryTime;
}