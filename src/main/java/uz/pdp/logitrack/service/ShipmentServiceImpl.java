package uz.pdp.logitrack.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.logitrack.dto.ShipmentDTO;
import uz.pdp.logitrack.dto.request.PageableDTO;
import uz.pdp.logitrack.dto.request.ShipmentRequestDTO;
import uz.pdp.logitrack.entity.Shipment;
import uz.pdp.logitrack.entity.Tariff;
import uz.pdp.logitrack.entity.User;
import uz.pdp.logitrack.entity.template.AbsLongEntity;
import uz.pdp.logitrack.enums.ShipmentStatus;
import uz.pdp.logitrack.exceptions.EntityNotFoundException;
import uz.pdp.logitrack.mapper.ShipmentMapper;
import uz.pdp.logitrack.projection.TrackingFilterProjection;
import uz.pdp.logitrack.repository.ShipmentRepository;
import uz.pdp.logitrack.repository.TariffRepository;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ShipmentServiceImpl implements ShipmentService {

    private final ShipmentRepository shipmentRepository;
    private final ShipmentMapper shipmentMapper;
    private final TariffRepository tariffRepository;
    private final ShipmentHistoryService shipmentHistoryService;

    @Override
    public TrackingFilterProjection getAllTracks(UUID trackingNumber) {

        return shipmentRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new EntityNotFoundException("TrackingNumber: " + trackingNumber + " not found", HttpStatus.NOT_FOUND));
    }

    @Override
    @Transactional
    public ShipmentDTO create(ShipmentRequestDTO shipmentRequestDTO) {

        Tariff tariff = tariffRepository.getByIdOrThrow(shipmentRequestDTO.getTariffId());

        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        Shipment shipment = new Shipment();

        shipment.setTrackingNumber(UUID.randomUUID());
        shipment.setStatus(ShipmentStatus.CREATED);
        shipment.setSender(currentUser);
        shipment.setAssignedCourier(null);
        shipment.setCurrentLocation(null);
        shipment.setRecipientAddress(shipmentRequestDTO.getRecipientAddress());
        shipment.setRecipientPhone(shipmentRequestDTO.getRecipientPhone());
        shipment.setWeight(shipmentRequestDTO.getWeight());
        shipment.setTariff(tariff);

        BigDecimal cost = tariff.getBasePrice().add(tariff.getPricePerKg().multiply(BigDecimal.valueOf(shipmentRequestDTO.getWeight())));

        if (tariff.getName().equalsIgnoreCase("Express"))
            cost = cost.multiply(BigDecimal.valueOf(2));

        shipment.setPrice(cost);

        shipmentRepository.save(shipment);

        shipmentHistoryService.addHistory(shipment, ShipmentStatus.CREATED, "Buyurtma yaratildi");

        return shipmentMapper.toDTO(shipment);
    }

    @Override
    public PageableDTO readAll(int page, int size) {

        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        Sort sort = Sort.by(AbsLongEntity.Fields.id).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Shipment> shipmentPage = shipmentRepository.findAllBySender(currentUser, pageable);

        return new PageableDTO(
                shipmentPage.getTotalPages(),
                shipmentPage.getNumber(),
                shipmentPage.getTotalElements(),
                shipmentPage.hasNext(),
                shipmentPage.hasPrevious(),
                shipmentMapper.toDTO(shipmentPage.getContent())
        );
    }

    @Override
    @Transactional
    public void createPay(Long id, String type) {

        Shipment shipment = shipmentRepository.getByIdOrThrow(id);

        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if (!shipment.getSender().getId().equals(user.getId()))
            throw new RuntimeException("Bu yuk sizniki emas !!!");

        if (shipment.isPaid())
            throw new IllegalStateException("Bu yuk uchun allaqachon to'lov qilingan!");

        shipment.setPaid(true);
        shipment.setPaymentMethod(type);

        shipmentRepository.save(shipment);

        shipmentHistoryService.addHistory(shipment, shipment.getStatus(), "To'lov muvaffaqiyatli amalga oshirildi (" + shipment.getPrice() + " so'm)");
    }

}
