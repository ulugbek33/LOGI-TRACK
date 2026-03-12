package uz.pdp.logitrack.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uz.pdp.logitrack.entity.ShipmentHistory;

public interface ShipmentHistoryRepository extends JpaRepository<ShipmentHistory, Long> {
}