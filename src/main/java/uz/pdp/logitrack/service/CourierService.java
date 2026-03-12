package uz.pdp.logitrack.service;

import uz.pdp.logitrack.dto.ShipmentDTO;

import java.util.List;

public interface CourierService {

    List<ShipmentDTO> getCourier();

    ShipmentDTO edit(Long id);
}
