package uz.pdp.logitrack.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import uz.pdp.logitrack.entity.template.AbsLongEntity;
import uz.pdp.logitrack.enums.ShipmentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
public class Shipment extends AbsLongEntity {

    @Column(nullable = false, unique = true)
    private UUID trackingNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id")
    private User sender;

    private String recipientAddress;

    private String recipientPhone;

    private Double weight;

    @Enumerated(EnumType.STRING)
    private ShipmentStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "currentLocation_id")
    private Warehouse currentLocation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignedCourier_id")
    private User assignedCourier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tariff_id")
    private Tariff tariff;

    private BigDecimal price;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "delivery_route_id")
    private DeliveryRoute deliveryRoute;

    @OneToMany(mappedBy = "shipment")
    private List<ShipmentHistory> histories;

    @Column(columnDefinition = "boolean default false")
    private boolean isPaid;

    private String paymentMethod;

    private LocalDateTime deliveryTime;
}
