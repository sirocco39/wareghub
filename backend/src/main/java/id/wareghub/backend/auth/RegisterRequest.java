package id.wareghub.backend.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
    @NotBlank(message = "Nama lengkap wajib diisi") 
    @Size(max = 50, message = "Nama lengkap maksimal 50 karakter") 
    String fullName,

    @NotBlank(message = "Username wajib diisi")
    @Pattern(regexp = "^[a-z0-9_]{3,20}$",  message = "Username 3–20 karakter: huruf kecil, angka, atau underscore")
    @Size(max = 20, message = "Username maksimal 20 karakter")
    String username,

    @NotBlank(message = "Email wajib diisi")
    @Email(message = "Format email tidak valid")
    @Size(max = 255, message = "Email maksimal 255 karakter")
    String email,

    @NotBlank(message = "Kata sandi wajib diisi")
    @Size(min = 8, message = "Kata sandi minimal 8 karakter")
    @Size(max = 72, message = "Kata sandi maksimal 72 karakter")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[^A-Za-z0-9]).*$",
         message = "Kata sandi harus mengandung huruf, angka, dan simbol")
    String password,

    @NotBlank(message = "Konfirmasi kata sandi wajib diisi")
    String confirmPassword
) {}
