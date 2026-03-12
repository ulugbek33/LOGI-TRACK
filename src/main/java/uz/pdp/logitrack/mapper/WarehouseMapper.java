package uz.pdp.logitrack.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;
import uz.pdp.logitrack.dto.UserDTO;
import uz.pdp.logitrack.dto.WarehouseDTO;
import uz.pdp.logitrack.dto.security.RegisterDTO;
import uz.pdp.logitrack.entity.User;
import uz.pdp.logitrack.entity.Warehouse;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE,
        componentModel = MappingConstants.ComponentModel.SPRING)
public interface WarehouseMapper {

    @Mapping(target = "managerId", source = "manager.id")
    WarehouseDTO toDTO(Warehouse warehouse);

    @Mapping(target = "manager.id", source = "managerId")
    Warehouse toEntity(WarehouseDTO warehouseDTO);
}