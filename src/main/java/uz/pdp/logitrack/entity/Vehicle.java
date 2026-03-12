package uz.pdp.logitrack.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import uz.pdp.logitrack.entity.template.AbsLongEntity;
import uz.pdp.logitrack.enums.TypeEnum;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
public class Vehicle extends AbsLongEntity {

    private String plateNumber;

    @Enumerated(EnumType.STRING)
    private TypeEnum type;

    private Double capacityKg;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "currentDriver_id")
    private User currentDriver;

}
