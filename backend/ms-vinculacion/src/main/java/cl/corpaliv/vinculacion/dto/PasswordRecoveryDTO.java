package cl.corpaliv.vinculacion.dto;

public final class PasswordRecoveryDTO {

    private PasswordRecoveryDTO() {
    }

    public record Solicitar(
            String correo
    ) {
    }

    public record Restablecer(
            String correo,
            String token,
            String nuevaPassword
    ) {
    }

    public record Mensaje(
            String mensaje
    ) {
    }
}