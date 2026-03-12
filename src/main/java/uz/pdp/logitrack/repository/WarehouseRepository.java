package uz.pdp.logitrack.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import uz.pdp.logitrack.entity.Tariff;
import uz.pdp.logitrack.entity.Warehouse;
import uz.pdp.logitrack.exceptions.EntityNotFoundException;

public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {

    default Warehouse getByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Warehouse not found with id: " + id, HttpStatus.NOT_FOUND));
    }
}