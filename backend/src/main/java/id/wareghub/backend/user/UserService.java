package id.wareghub.backend.user;

import org.springframework.stereotype.Service;

import id.wareghub.backend.common.NotFoundException;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserResponse getById(Long id) {
        return userRepository.findById(id)
                .map(u -> new UserResponse(u.getId(), u.getFullName(), u.getUsername(), u.getEmail()))
                .orElseThrow(() -> new NotFoundException("Pengguna tidak ditemukan"));
    }
}