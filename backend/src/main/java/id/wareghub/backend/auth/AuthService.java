package id.wareghub.backend.auth;

import java.time.Instant;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import id.wareghub.backend.common.FieldValidationException;
import id.wareghub.backend.user.User;
import id.wareghub.backend.user.UserRepository;
import id.wareghub.backend.user.UserResponse;
import jakarta.transaction.Transactional;

@Service 
public class AuthService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final long accessTokenTtlSeconds;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtEncoder jwtEncoder,
                       @Value("${wareghub.jwt.access-token-ttl-seconds}") long accessTokenTtlSeconds) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        this.accessTokenTtlSeconds = accessTokenTtlSeconds;
    }

    @Transactional 
    public UserResponse register(RegisterRequest request) {
        if (!request.password().equals(request.confirmPassword())) {
            throw new FieldValidationException("confirmPassword", "Konfirmasi kata sandi tidak sesuai");
        }

        String email = request.email().strip().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmail(email)) {
            throw new FieldValidationException("email", "Email sudah terdaftar");
        }

        if (userRepository.existsByUsername(request.username())) {
            throw new FieldValidationException("username", "Username sudah terdaftar");
        }

        String passwordHash = passwordEncoder.encode(request.password());
        User newUser = userRepository.save(new User(request.fullName(), request.username(), email, passwordHash));

        return new UserResponse(newUser.getId(), newUser.getFullName(), newUser.getUsername(), newUser.getEmail());
    }

    public LoginResponse login(LoginRequest request) {
        String email = request.email().strip().toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmail(email)
                .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(InvalidCredentialsException::new);

        return new LoginResponse(createAccessToken(user), "Bearer", accessTokenTtlSeconds);
    }

    private String createAccessToken(User user) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("wareghub")
                .subject(user.getId().toString())
                .issuedAt(now)
                .expiresAt(now.plusSeconds(accessTokenTtlSeconds))
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
