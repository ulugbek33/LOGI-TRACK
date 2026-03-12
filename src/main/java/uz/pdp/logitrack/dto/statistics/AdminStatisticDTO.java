package uz.pdp.logitrack.dto.statistics;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class AdminStatisticDTO {

    private Long shipmentsCount;

    private Long price;

    private Double countByStatus;
}
