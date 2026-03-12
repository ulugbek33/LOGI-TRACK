package uz.pdp.logitrack.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import uz.pdp.logitrack.entity.template.AbsLongEntity;
import uz.pdp.logitrack.enums.ShipmentStatus;
import uz.pdp.logitrack.enums.StatusEnum;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
public class ShipmentHistory extends AbsLongEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_id")
    private Shipment shipment;

    @Enumerated(EnumType.STRING)
    private ShipmentStatus status;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String location;

}
