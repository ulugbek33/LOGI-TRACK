package uz.pdp.logitrack.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;
import uz.pdp.logitrack.dto.UserDTO;
import uz.pdp.logitrack.dto.security.RegisterDTO;
import uz.pdp.logitrack.entity.User;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE,
        componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserMapper {

    UserDTO toDTO(User user);

    User toEntity(RegisterDTO userDTO);

    User toEntity(UserDTO userDTO);
}