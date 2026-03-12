package uz.pdp.logitrack.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import uz.pdp.logitrack.dto.ShipmentDTO;
import uz.pdp.logitrack.enums.ShipmentStatus;
import uz.pdp.logitrack.service.CourierService;

import java.util.List;

@RestController
@RequestMapping("/api/courier")
@RequiredArgsConstructor
public class CourierController {

    private final CourierService courierService;

    @GetMapping("/tasks")
    @PreAuthorize("hasRole('COURIER')")
    public List<ShipmentDTO> getCourierTasks() {
        return courierService.getCourier();
    }

    @PutMapping("/shipment/{id}/status")
    @PreAuthorize("hasRole('COURIER')")
    public ShipmentDTO updateStatus(@PathVariable Long id) {
        return courierService.edit(id);
    }

}
