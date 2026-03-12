package uz.pdp.logitrack.entity;

import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import uz.pdp.logitrack.entity.template.AbsLongEntity;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
public class Tariff extends AbsLongEntity {

    private String name;

    private BigDecimal basePrice;

    private BigDecimal pricePerKg;

    private BigDecimal pricePerKm;

    private Integer estimatedDays;

}
