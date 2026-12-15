package cl.corpaliv.vinculacion;

import cl.corpaliv.vinculacion.dto.UsuarioDTO;
import cl.corpaliv.vinculacion.model.RolUsuario;
import cl.corpaliv.vinculacion.model.Usuario;
import cl.corpaliv.vinculacion.repository.UsuarioRepository;
import cl.corpaliv.vinculacion.service.UsuarioService;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UsuarioServiceTest {
    private UsuarioRepository repo;
    private PasswordEncoder encoder;
    private UsuarioService service;

    @BeforeEach void preparar() {
        repo = mock(UsuarioRepository.class);
        encoder = mock(PasswordEncoder.class);
        service = new UsuarioService(repo, encoder);
    }

    @Test void registroAsignaColaboradorYGuardaHash() {
        when(encoder.encode("clave123")).thenReturn("hash");
        when(repo.save(any(Usuario.class))).thenAnswer(a -> a.getArgument(0));
        var perfil = service.registrar(new UsuarioDTO.Registro(" Ana ", "ANA@example.com", "ana", "clave123"));
        assertEquals(RolUsuario.COLABORADOR, perfil.rol());
        assertEquals("ana@example.com", perfil.correo());
        var captor = org.mockito.ArgumentCaptor.forClass(Usuario.class);
        verify(repo).save(captor.capture());
        assertEquals("hash", captor.getValue().passwordHash);
    }

    @Test void rechazaCorreoDuplicadoYDatosInvalidos() {
        when(repo.existsByCorreoIgnoreCase("ana@example.com")).thenReturn(true);
        assertEquals(HttpStatus.CONFLICT, assertThrows(ResponseStatusException.class,
            () -> service.registrar(new UsuarioDTO.Registro("Ana", "ana@example.com", "ana", "clave123"))).getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, assertThrows(ResponseStatusException.class,
            () -> service.registrar(new UsuarioDTO.Registro("Ana", "incorrecto", "ana", "clave123"))).getStatusCode());
        verify(repo, never()).save(any());
    }

    @Test void administradorNoPuedeCambiarSuPropiaCuenta() {
        var admin = new Usuario("Admin", "admin@example.com", "admin", "hash", RolUsuario.ADMINISTRADOR);
        when(repo.findById(1L)).thenReturn(Optional.of(admin));
        assertEquals(HttpStatus.CONFLICT, assertThrows(ResponseStatusException.class,
            () -> service.cambiarRol(1L, new UsuarioDTO.CambioRol(RolUsuario.COLABORADOR), "admin")).getStatusCode());
        assertEquals(HttpStatus.CONFLICT, assertThrows(ResponseStatusException.class,
            () -> service.cambiarEstado(1L, new UsuarioDTO.CambioEstado(false), "admin")).getStatusCode());
        verify(repo, never()).save(any());
    }

    @Test void administradorPuedeCambiarRolDeOtraCuenta() {
        var usuario = new Usuario("Ana", "ana@example.com", "ana", "hash", RolUsuario.COLABORADOR);
        when(repo.findById(2L)).thenReturn(Optional.of(usuario));
        when(repo.save(usuario)).thenReturn(usuario);
        var resultado = service.cambiarRol(2L, new UsuarioDTO.CambioRol(RolUsuario.GESTOR), "admin");
        assertEquals(RolUsuario.GESTOR, resultado.rol());
    }
}
