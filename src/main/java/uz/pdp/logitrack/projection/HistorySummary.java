package uz.pdp.logitrack.projection;

import uz.pdp.logitrack.enums.ShipmentStatus;

import java.time.LocalDateTime;

public interface HistorySummary {

    ShipmentStatus getStatus();

    String getDescription();

    LocalDateTime getCreatedAt();

    String getLocation();
}
