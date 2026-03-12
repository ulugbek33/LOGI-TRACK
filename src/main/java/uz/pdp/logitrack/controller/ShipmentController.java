package uz.pdp.logitrack.controller;

import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import uz.pdp.logitrack.dto.ShipmentDTO;
import uz.pdp.logitrack.dto.request.PageableDTO;
import uz.pdp.logitrack.dto.request.ShipmentRequestDTO;
import uz.pdp.logitrack.projection.TrackingFilterProjection;
import uz.pdp.logitrack.service.ShipmentService;

import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ShipmentController {

    private final ShipmentService shipmentService;

    @GetMapping("/public/track/{trackingNumber}")
    public TrackingFilterProjection getAllTracks(@RequestParam UUID trackingNumber) {
        return shipmentService.getAllTracks(trackingNumber);
    }

    @GetMapping("/shipments/my")
    @PreAuthorize("hasAnyRole('ADMIN','CLIENT')")
    public PageableDTO getMyShipments(@Parameter(description = "Page number", example = "0")
                                      @RequestParam(value = "page", defaultValue = "0") int page,
                                      @Parameter(description = "Page size", example = "10")
                                      @RequestParam(value = "size", defaultValue = "10") int size) {
        return shipmentService.readAll(page, size);
    }

    @PostMapping("/shipments")
    @PreAuthorize("hasRole('CLIENT')")
    public ShipmentDTO createShipment(@RequestBody @Valid ShipmentRequestDTO shipmentRequestDTO) {
        return shipmentService.create(shipmentRequestDTO);
    }

    @PostMapping("/shipments/{id}/pay")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<?> createPay(@PathVariable Long id, @RequestParam(defaultValue = "CLICK") String type) {

        shipmentService.createPay(id, type);

        return ResponseEntity.ok("To'lov qabul qilindi ✅");
    }

}

