package uz.pdp.logitrack.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpStatus;
import uz.pdp.logitrack.entity.Shipment;
import uz.pdp.logitrack.entity.ShipmentHistory;
import uz.pdp.logitrack.entity.User;
import uz.pdp.logitrack.enums.ShipmentStatus;
import uz.pdp.logitrack.exceptions.EntityNotFoundException;
import uz.pdp.logitrack.projection.TrackingFilterProjection;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ShipmentRepository extends JpaRepository<Shipment, Long> {

    default Shipment getByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Shipment not found with id :" + id, HttpStatus.NOT_FOUND));
    }

    Optional<TrackingFilterProjection> findByTrackingNumber(UUID trackingNumber);

    Page<Shipment> findAllBySender(User sender, Pageable pageable);

    Shipment getByTrackingNumber(UUID trackingNumber);

    List<Shipment> findByAssignedCourierAndStatus(User assignedCourier, ShipmentStatus status);
}