package uz.pdp.logitrack.service;

import uz.pdp.logitrack.entity.Shipment;
import uz.pdp.logitrack.enums.ShipmentStatus;

public interface ShipmentHistoryService {
    void addHistory(Shipment shipment, ShipmentStatus shipmentStatus, String comment);
}
