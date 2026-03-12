package uz.pdp.logitrack.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uz.pdp.logitrack.dto.statistics.AdminStatisticDTO;
import uz.pdp.logitrack.projection.CourierPerformance;
import uz.pdp.logitrack.service.AdminService;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/stats")
    public AdminStatisticDTO getStats() {
        return adminService.statistics();
    }

    @GetMapping("/couriers/performance")
    public List<CourierPerformance> getCourierPerformance() {
        return adminService.performance();
    }

}
