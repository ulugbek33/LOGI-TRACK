package uz.pdp.logitrack.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uz.pdp.logitrack.entity.Vehicle;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
}