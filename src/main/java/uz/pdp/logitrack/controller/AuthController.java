package uz.pdp.logitrack.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import uz.pdp.logitrack.dto.security.LoginDTO;
import uz.pdp.logitrack.dto.security.RegisterDTO;
import uz.pdp.logitrack.dto.security.TokenDTO;
import uz.pdp.logitrack.service.security.AuthService;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @GetMapping("/verify")
    public TokenDTO verify(@RequestParam String refreshToken) {
        return authService.verify(refreshToken);
    }

    @PostMapping("/login")
    public TokenDTO login(@RequestBody LoginDTO loginDTO) {
        return authService.login(loginDTO);
    }

    @PostMapping("/register")
    public TokenDTO register(@RequestBody RegisterDTO registerDTO) {
        return authService.register(registerDTO);
    }

}
