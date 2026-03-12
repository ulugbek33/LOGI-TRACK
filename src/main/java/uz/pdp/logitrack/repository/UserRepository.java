package uz.pdp.logitrack.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.http.HttpStatus;
import uz.pdp.logitrack.entity.User;
import uz.pdp.logitrack.exceptions.EntityNotFoundException;
import uz.pdp.logitrack.projection.AdminStatistics;
import uz.pdp.logitrack.projection.CourierPerformance;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    default User getByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + id, HttpStatus.NOT_FOUND));
    }

    boolean existsByUsername(String username);

    @Query(value = """
            SELECT 
                COUNT(*) as shipmentsCount,
                COALESCE(SUM(price), 0) as price,
                CASE 
                    WHEN COUNT(*) = 0 THEN 0.0 
                    ELSE (SUM(CASE WHEN status = 'DELIVERED' THEN 1 ELSE 0 END) * 100.0) / COUNT(*) 
                END as countByStatus
            FROM shipment;
            """, nativeQuery = true)
    AdminStatistics getAdminStatistics();

    @Query(value = """
            select u.full_name as courier,
                   count(*)    as deliveredCount
            from shipment
                     join users u on shipment.assigned_courier_id = u.id
            where shipment.status = 'DELIVERED'
            group by u.id, u.full_name
            order by deliveredCount desc;
            """, nativeQuery = true)
    List<CourierPerformance> getCourierPerformance();
}