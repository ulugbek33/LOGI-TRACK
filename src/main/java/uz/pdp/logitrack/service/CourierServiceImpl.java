package uz.pdp.logitrack.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.logitrack.dto.ShipmentDTO;
import uz.pdp.logitrack.entity.Shipment;
import uz.pdp.logitrack.entity.User;
import uz.pdp.logitrack.enums.ShipmentStatus;
import uz.pdp.logitrack.mapper.ShipmentMapper;
import uz.pdp.logitrack.repository.ShipmentRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CourierServiceImpl implements CourierService {

    private final ShipmentRepository shipmentRepository;
    private final ShipmentMapper shipmentMapper;
    private final ShipmentHistoryService shipmentHistoryService;
    private final EmailService emailService;
//    private final SmsService smsService;

    @Override
    public List<ShipmentDTO> getCourier() {

        User courier = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        List<Shipment> shipments = shipmentRepository.findByAssignedCourierAndStatus(courier, ShipmentStatus.IN_TRANSIT);

        return shipmentMapper.toDTO(shipments);
    }

    @Override
    @Transactional
    public ShipmentDTO edit(Long id) {

        User courier = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        Shipment shipment = shipmentRepository.getByIdOrThrow(id);

        if (shipment.getAssignedCourier() == null || !shipment.getAssignedCourier().getId().equals(courier.getId()))
            throw new AccessDeniedException("Siz bu yukni o'zgartirish huquqiga ega emassiz! (Bu yuk sizga biriktirilmagan)");

        if (shipment.getStatus() != ShipmentStatus.IN_TRANSIT)
            throw new IllegalStateException("Yukni yetkazish uchun u 'Yo'lda' (IN_TRANSIT) bo'lishi kerak. Hozirgi status: " + shipment.getStatus());

        shipment.setStatus(ShipmentStatus.DELIVERED);
        shipment.setDeliveryTime(LocalDateTime.now());

        shipmentRepository.save(shipment);

        shipmentHistoryService.addHistory(shipment, ShipmentStatus.DELIVERED, String.format("Yuk mijozga muvafaqqiyatli yetkazib berildi. Kuryer %s ", courier.getFullName()));

        String subject = "Yukingiz yetkazib berildi! 📦";
        String message = Stgitring.format("Assalomu alaykum! \n\nSizning %s raqamli yukingiz muvaffaqiyatli yetkazib berildi.\nXizmatimizdan foydalanganingiz uchun rahmat!", shipment.getTrackingNumber());

        if (shipment.getSender().getEmail() != null) {
            emailService.sendEmail(shipment.getSender().getEmail(), subject, message);
        }

        return shipmentMapper.toDTO(shipment);
    }

}
