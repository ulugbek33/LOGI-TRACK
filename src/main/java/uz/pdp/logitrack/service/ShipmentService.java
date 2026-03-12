package uz.pdp.logitrack.service;

import uz.pdp.logitrack.dto.ShipmentDTO;
import uz.pdp.logitrack.dto.request.PageableDTO;
import uz.pdp.logitrack.dto.request.ShipmentRequestDTO;
import uz.pdp.logitrack.projection.TrackingFilterProjection;

import java.util.UUID;

public interface ShipmentService {

    TrackingFilterProjection getAllTracks(UUID trackingNumber);

    ShipmentDTO create(ShipmentRequestDTO shipmentRequestDTO);

    PageableDTO readAll(int page, int size);

    void createPay(Long id, String type);
}
