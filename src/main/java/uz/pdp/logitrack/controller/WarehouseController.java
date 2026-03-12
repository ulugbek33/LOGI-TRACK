package uz.pdp.logitrack.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uz.pdp.logitrack.dto.ShipmentDTO;
import uz.pdp.logitrack.dto.WarehouseDTO;
import uz.pdp.logitrack.dto.request.DispatchRequestDTO;
import uz.pdp.logitrack.dto.request.WarehouseRequestDTO;
import uz.pdp.logitrack.service.WarehouseService;

@RestController
@RequestMapping("/api/warehouse")
@RequiredArgsConstructor
public class WarehouseController {

    private final WarehouseService warehouseService;

    @PostMapping("/receive")
    @PreAuthorize("hasRole('MANAGER')")
    public ShipmentDTO receive(@RequestBody @Valid WarehouseRequestDTO warehouseRequestDTO) {
        return warehouseService.create(warehouseRequestDTO);
    }

    @PostMapping("/dispatch")
    @PreAuthorize("hasRole('MANAGER')")
    public ShipmentDTO dispatch(@RequestBody @Valid DispatchRequestDTO dispatchRequestDTO) {
        return warehouseService.createDispatch(dispatchRequestDTO);
    }

}
