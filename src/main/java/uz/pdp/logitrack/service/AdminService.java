package uz.pdp.logitrack.service;

import uz.pdp.logitrack.dto.statistics.AdminStatisticDTO;
import uz.pdp.logitrack.projection.CourierPerformance;

import java.util.List;

public interface AdminService {

    AdminStatisticDTO statistics();

    List<CourierPerformance> performance();

}
