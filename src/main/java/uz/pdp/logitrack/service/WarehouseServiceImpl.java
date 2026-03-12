package uz.pdp.logitrack.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.logitrack.dto.ShipmentDTO;
import uz.pdp.logitrack.dto.WarehouseDTO;
import uz.pdp.logitrack.dto.request.DispatchRequestDTO;
import uz.pdp.logitrack.dto.request.WarehouseRequestDTO;
import uz.pdp.logitrack.entity.Shipment;
import uz.pdp.logitrack.entity.User;
import uz.pdp.logitrack.entity.Warehouse;
import uz.pdp.logitrack.enums.ShipmentStatus;
import uz.pdp.logitrack.exceptions.EntityNotFoundException;
import uz.pdp.logitrack.mapper.ShipmentMapper;
import uz.pdp.logitrack.mapper.WarehouseMapper;
import uz.pdp.logitrack.repository.ShipmentRepository;
import uz.pdp.logitrack.repository.UserRepository;
import uz.pdp.logitrack.repository.WarehouseRepository;

@Service
@RequiredArgsConstructor
public class WarehouseServiceImpl implements WarehouseService {

    private final WarehouseRepository warehouseRepository;
    private final ShipmentRepository shipmentRepository;
    private final ShipmentHistoryService shipmentHistoryService;
    private final ShipmentMapper shipmentMapper;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public ShipmentDTO create(WarehouseRequestDTO warehouseRequestDTO) {

        Warehouse warehouse = warehouseRepository.getByIdOrThrow(warehouseRequestDTO.getWarehouseId());

        Shipment shipment = shipmentRepository.getByTrackingNumber(warehouseRequestDTO.getTrackingNumber());

        if (shipment == null)
            throw new EntityNotFoundException("Bunday tracking numberli yuk topilmadi : " + warehouseRequestDTO.getTrackingNumber(), HttpStatus.NOT_FOUND);

        if (shipment.getStatus() == ShipmentStatus.DELIVERED)
            throw new IllegalStateException("Bu yuk allaqachon yetkazib berilgan !!!");

        shipment.setStatus(ShipmentStatus.IN_WAREHOUSE);
        shipment.setCurrentLocation(warehouse);

        shipmentRepository.save(shipment);

        shipmentHistoryService.addHistory(shipment, ShipmentStatus.IN_WAREHOUSE, String.format("Omborga qabul qilindi. Ombor %s", warehouse.getName()));

        return shipmentMapper.toDTO(shipment);
    }

    @Override
    @Transactional
    public ShipmentDTO createDispatch(DispatchRequestDTO dispatchRequestDTO) {

        Shipment shipment = shipmentRepository.getByIdOrThrow(dispatchRequestDTO.getShipmentId());

        User assignedCourier = userRepository.getByIdOrThrow(dispatchRequestDTO.getCourierId());

        if (shipment.getStatus() != ShipmentStatus.IN_WAREHOUSE)
            throw new IllegalStateException("Yuk omborda emas (Status: " + shipment.getStatus() + "), uni jo'nata olmaysiz.");

        if (!assignedCourier.getRole().name().equals("COURIER"))
            throw new IllegalArgumentException("Tanlangan xodim kuryer emas !!!");

        shipment.setStatus(ShipmentStatus.IN_TRANSIT);
        shipment.setAssignedCourier(assignedCourier);
        shipment.setCurrentLocation(null);

        shipmentRepository.save(shipment);

        shipmentHistoryService.addHistory(shipment, ShipmentStatus.IN_TRANSIT, String.format("Ombordan yuk chiqib ketdi. Kuryer %s", assignedCourier.getFullName()));

        return shipmentMapper.toDTO(shipment);
    }

}
