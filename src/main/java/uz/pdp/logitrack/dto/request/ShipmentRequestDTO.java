package uz.pdp.logitrack.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ShipmentRequestDTO {

    @NotBlank
    private String recipientAddress;

    @NotBlank
    private String recipientPhone;

    @NotNull
    @Positive
    private Double weight;

    @NotNull
    private Long tariffId;

}
