package id.wareghub.backend.auth;

public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException() {
        super("Email atau kata sandi salah");
    }
}