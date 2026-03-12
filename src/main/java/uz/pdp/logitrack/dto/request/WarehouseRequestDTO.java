package uz.pdp.logitrack.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class WarehouseRequestDTO {

    private UUID trackingNumber;

    private Long warehouseId;
}
