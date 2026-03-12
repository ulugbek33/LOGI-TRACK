package uz.pdp.logitrack.service.security;

import org.springframework.security.core.userdetails.UserDetailsService;
import uz.pdp.logitrack.dto.security.LoginDTO;
import uz.pdp.logitrack.dto.security.RegisterDTO;
import uz.pdp.logitrack.dto.security.TokenDTO;

public interface AuthService extends UserDetailsService {

    TokenDTO verify(String refreshToken);

    TokenDTO login(LoginDTO loginDTO);

    TokenDTO register(RegisterDTO registerDTO);
}
