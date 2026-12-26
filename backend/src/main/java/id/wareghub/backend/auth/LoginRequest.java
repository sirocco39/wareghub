package id.wareghub.backend.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
    @NotBlank(message = "Email wajib diisi")
    @Email(message = "Format email tidak valid")
    String email,

    @NotBlank(message = "Kata sandi wajib diisi")
    String password
){}
