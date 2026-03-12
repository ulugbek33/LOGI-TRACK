package uz.pdp.logitrack.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import uz.pdp.logitrack.dto.statistics.AdminStatisticDTO;
import uz.pdp.logitrack.projection.AdminStatistics;
import uz.pdp.logitrack.projection.CourierPerformance;
import uz.pdp.logitrack.repository.UserRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;

    @Override
    public AdminStatisticDTO statistics() {

        AdminStatistics adminStatistics = userRepository.getAdminStatistics();

        return new AdminStatisticDTO(
                adminStatistics.getShipmentsCount(),
                adminStatistics.getPrice(),
                adminStatistics.getCountByStatus()
        );
    }

    @Override
    public List<CourierPerformance> performance() {

        return userRepository.getCourierPerformance();
    }

}
