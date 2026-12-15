package cl.corpaliv.vinculacion.dto;

import cl.corpaliv.vinculacion.model.RolUsuario;

public final class UsuarioDTO {

    private UsuarioDTO() {
    }

    public record Registro(
            String nombreCompleto,
            String correo,
            String nombreUsuario,
            String password
    ) {
    }

    public record ActualizarPerfil(
            String nombreCompleto,
            String correo
    ) {
    }

    public record Perfil(
            Long id,
            String nombreCompleto,
            String correo,
            String nombreUsuario,
            RolUsuario rol
    ) {
    }

    public record CuentaAdmin(
            Long id,
            String nombreCompleto,
            String correo,
            String nombreUsuario,
            RolUsuario rol,
            boolean activo
    ) {
    }

    public record CambioRol(
            RolUsuario rol
    ) {
    }

    public record CambioEstado(
            boolean activo
    ) {
    }
}