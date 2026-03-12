package uz.pdp.logitrack.service;

import jakarta.validation.Valid;
import uz.pdp.logitrack.dto.ShipmentDTO;
import uz.pdp.logitrack.dto.WarehouseDTO;
import uz.pdp.logitrack.dto.request.DispatchRequestDTO;
import uz.pdp.logitrack.dto.request.WarehouseRequestDTO;

public interface WarehouseService {

    ShipmentDTO create(WarehouseRequestDTO warehouseRequestDTO);

    ShipmentDTO createDispatch(DispatchRequestDTO dispatchRequestDTO);

}
