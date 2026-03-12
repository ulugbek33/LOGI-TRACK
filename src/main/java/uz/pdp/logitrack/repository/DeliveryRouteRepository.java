package uz.pdp.logitrack.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uz.pdp.logitrack.entity.DeliveryRoute;

public interface DeliveryRouteRepository extends JpaRepository<DeliveryRoute, Long> {
}