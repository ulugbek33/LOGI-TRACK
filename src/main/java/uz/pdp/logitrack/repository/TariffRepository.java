package uz.pdp.logitrack.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import uz.pdp.logitrack.entity.Tariff;
import uz.pdp.logitrack.exceptions.EntityNotFoundException;

public interface TariffRepository extends JpaRepository<Tariff, Long> {

    default Tariff getByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Tariff not found with id: " + id, HttpStatus.NOT_FOUND));
    }
}