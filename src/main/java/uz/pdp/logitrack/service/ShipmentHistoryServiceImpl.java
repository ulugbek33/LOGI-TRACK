package uz.pdp.logitrack.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.logitrack.entity.Shipment;
import uz.pdp.logitrack.entity.ShipmentHistory;
import uz.pdp.logitrack.entity.User;
import uz.pdp.logitrack.enums.ShipmentStatus;
import uz.pdp.logitrack.repository.ShipmentHistoryRepository;
import uz.pdp.logitrack.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class ShipmentHistoryServiceImpl implements ShipmentHistoryService {

    private final ShipmentHistoryRepository shipmentHistoryRepository;

    @Override
    @Transactional
    public void addHistory(Shipment shipment, ShipmentStatus shipmentStatus, String comment) {

        ShipmentHistory shipmentHistory = new ShipmentHistory();

        shipmentHistory.setShipment(shipment);
        shipmentHistory.setStatus(shipmentStatus);
        shipmentHistory.setDescription(comment);

        shipmentHistoryRepository.save(shipmentHistory);
    }

}
