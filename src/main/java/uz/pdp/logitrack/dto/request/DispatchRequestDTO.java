package uz.pdp.logitrack.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class DispatchRequestDTO {

    private Long shipmentId;

    private Long courierId;
}
