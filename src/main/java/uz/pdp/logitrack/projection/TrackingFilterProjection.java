package uz.pdp.logitrack.projection;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.beans.factory.annotation.Value;
import uz.pdp.logitrack.dto.ShipmentHistoryDTO;
import uz.pdp.logitrack.entity.Warehouse;
import uz.pdp.logitrack.enums.ShipmentStatus;

import java.util.List;
import java.util.UUID;

public interface TrackingFilterProjection {

    UUID getTrackingNumber();

    ShipmentStatus getStatus();

    @JsonIgnore
    Warehouse getCurrentLocation();

    @JsonProperty("currentLocation")
    default String getLocationName() {
        if (getCurrentLocation() == null)
            return "Yo'lda (In Transit)";

        return getCurrentLocation().getLocation();
    }

    List<HistorySummary> getHistories();
}
