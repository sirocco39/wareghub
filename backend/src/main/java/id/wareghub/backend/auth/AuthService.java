package id.wareghub.backend.auth;

import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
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

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional 
    public UserResponse register(RegisterRequest request) {
        if (!request.password().equals(request.confirmPassword())) {
            throw new FieldValidationException("confirmPassword", "Konfirmasi kata sandi tidak sesuai");
        }

        String email = request.email().strip().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmail(request.email())) {
            throw new FieldValidationException("email", "Email sudah terdaftar");
        }

        if (userRepository.existsByUsername(request.username())) {
            throw new FieldValidationException("username", "Username sudah terdaftar");
        }

        String passwordHash = passwordEncoder.encode(request.password());
        User newUser = userRepository.save(new User(request.fullName(), request.username(), email, passwordHash));

        return new UserResponse(newUser.getId(), newUser.getFullName(), newUser.getUsername(), newUser.getEmail());
    }
}
