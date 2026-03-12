package uz.pdp.logitrack.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;
import uz.pdp.logitrack.dto.ShipmentDTO;
import uz.pdp.logitrack.dto.UserDTO;
import uz.pdp.logitrack.dto.security.RegisterDTO;
import uz.pdp.logitrack.entity.Shipment;
import uz.pdp.logitrack.entity.User;

import java.util.List;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE,
        componentModel = MappingConstants.ComponentModel.SPRING)
public interface ShipmentMapper {

    @Mapping(target = "senderId", source = "sender.id")
    @Mapping(target = "currentLocationId", source = "currentLocation.id")
    @Mapping(target = "assignedCourierId", source = "assignedCourier.id")
    @Mapping(target = "tariffId", source = "tariff.id")
    @Mapping(target = "deliveryRouteId", source = "deliveryRoute.id")
    ShipmentDTO toDTO(Shipment shipment);

    @Mapping(source = "senderId", target = "sender.id")
    @Mapping(source = "currentLocationId", target = "currentLocation.id")
    @Mapping(source = "assignedCourierId", target = "assignedCourier.id")
    @Mapping(source = "tariffId", target = "tariff.id")
    @Mapping(source = "deliveryRouteId", target = "deliveryRoute.id")
    Shipment toEntity(ShipmentDTO shipmentDTO);

    List<ShipmentDTO> toDTO(List<Shipment> shipments);
}