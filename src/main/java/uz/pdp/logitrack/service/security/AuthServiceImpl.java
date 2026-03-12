package uz.pdp.logitrack.service.security;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.logitrack.dto.security.LoginDTO;
import uz.pdp.logitrack.dto.security.RegisterDTO;
import uz.pdp.logitrack.dto.security.TokenDTO;
import uz.pdp.logitrack.entity.User;
import uz.pdp.logitrack.enums.RoleEnum;
import uz.pdp.logitrack.enums.StatusEnum;
import uz.pdp.logitrack.mapper.UserMapper;
import uz.pdp.logitrack.exceptions.EntityAlreadyException;
import uz.pdp.logitrack.exceptions.EntityNotFoundException;
import uz.pdp.logitrack.exceptions.PasswordIncorrectException;
import uz.pdp.logitrack.repository.UserRepository;

import java.util.Date;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final JWTService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Override
    public TokenDTO verify(String refreshToken) {

        String username = jwtService.verifyToken(refreshToken);

        if (username == null)
            throw new EntityNotFoundException("Invalid refresh token:" + refreshToken, HttpStatus.UNAUTHORIZED);

        String accessToken = jwtService.generateToken(username, new Date(System.currentTimeMillis() + 3 * 3600 * 1000));

        return new TokenDTO(accessToken, username);
    }

    @Override
    @Transactional
    public TokenDTO login(LoginDTO loginDTO) {

        User user = loadUserByUsername(loginDTO.getUsername());

        boolean matches = passwordEncoder.matches(loginDTO.getPassword(), user.getPassword());

        if (!matches)
            throw new PasswordIncorrectException("Invalid username or password: " + loginDTO.getUsername(), HttpStatus.BAD_REQUEST);

        String accessToken = jwtService.generateToken(loginDTO.getUsername(), new Date(System.currentTimeMillis() + 3 * 3600 * 1000));
        String refreshToken = jwtService.generateToken(loginDTO.getUsername(), new Date(System.currentTimeMillis() + 12 * 3600 * 1000));

        return new TokenDTO(accessToken, refreshToken);

    }

    @Override
    @Transactional
    public TokenDTO register(RegisterDTO registerDTO) {

        boolean exists = userRepository.existsByUsername(registerDTO.getUsername());
        if (exists)
            throw new EntityAlreadyException("Username is already in use: " + registerDTO.getUsername(), HttpStatus.CONFLICT);

        User user = userMapper.toEntity(registerDTO);

        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setEmail(registerDTO.getEmail());
        user.setUsername(registerDTO.getUsername());
        user.setFullName(registerDTO.getFullName());
        user.setRole(RoleEnum.ADMIN);
        user.setStatus(StatusEnum.ACTIVE);

        userRepository.save(user);

        LoginDTO loginDTO = new LoginDTO(user.getUsername(), registerDTO.getPassword());

        return login(loginDTO);

    }

    @Override
    public User loadUserByUsername(String username) throws UsernameNotFoundException {

        Optional<User> user = userRepository.findByUsername(username);

        if (user.isEmpty())
            throw new EntityNotFoundException("User not found username : " + username, HttpStatus.NOT_FOUND);

        return user.get();
    }

}
