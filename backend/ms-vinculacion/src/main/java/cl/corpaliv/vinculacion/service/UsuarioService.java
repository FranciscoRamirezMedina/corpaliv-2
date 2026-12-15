package cl.corpaliv.vinculacion.service;

import cl.corpaliv.vinculacion.dto.UsuarioDTO;
import cl.corpaliv.vinculacion.model.RolUsuario;
import cl.corpaliv.vinculacion.model.Usuario;
import cl.corpaliv.vinculacion.repository.UsuarioRepository;

import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UsuarioDTO.Perfil registrar(UsuarioDTO.Registro datos) {
        if (datos == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debes enviar los datos del registro"
            );
        }

        String nombreCompleto = normalizar(datos.nombreCompleto());
        String correo = normalizar(datos.correo()).toLowerCase(Locale.ROOT);
        String nombreUsuario = normalizar(datos.nombreUsuario());
        String password = datos.password() == null ? "" : datos.password();

        validarNombre(nombreCompleto);
        validarCorreo(correo);
        validarNombreUsuario(nombreUsuario);
        validarPassword(password);

        if (usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una cuenta con ese correo"
            );
        }

        if (usuarioRepository.existsByNombreUsuarioIgnoreCase(nombreUsuario)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ese nombre de usuario ya está ocupado"
            );
        }

        Usuario usuario = new Usuario(
                nombreCompleto,
                correo,
                nombreUsuario,
                passwordEncoder.encode(password),
                RolUsuario.COLABORADOR
        );

        return convertirAPerfil(usuarioRepository.save(usuario));
    }

    @Transactional(readOnly = true)
    public UsuarioDTO.Perfil obtenerPerfil(String nombreUsuario) {
        return convertirAPerfil(buscarUsuarioActivo(nombreUsuario));
    }

    @Transactional
    public UsuarioDTO.Perfil actualizarPerfil(
            String nombreUsuario,
            UsuarioDTO.ActualizarPerfil datos
    ) {
        if (datos == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debes enviar los datos del perfil"
            );
        }

        String nombreCompleto = normalizar(datos.nombreCompleto());
        String correo = normalizar(datos.correo()).toLowerCase(Locale.ROOT);

        validarNombre(nombreCompleto);
        validarCorreo(correo);

        Usuario usuario = buscarUsuarioActivo(nombreUsuario);

        if (!usuario.correo.equalsIgnoreCase(correo)
                && usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una cuenta con ese correo"
            );
        }

        usuario.nombreCompleto = nombreCompleto;
        usuario.correo = correo;

        return convertirAPerfil(usuarioRepository.save(usuario));
    }

    @Transactional(readOnly = true)
    public List<UsuarioDTO.CuentaAdmin> listarCuentas() {
        return usuarioRepository.findAll()
                .stream()
                .map(this::convertirACuentaAdmin)
                .toList();
    }

    @Transactional
    public UsuarioDTO.CuentaAdmin cambiarRol(
            Long id,
            UsuarioDTO.CambioRol datos,
            String nombreAdministrador
    ) {
        if (datos == null || datos.rol() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debes indicar el rol nuevo"
            );
        }

        Usuario usuario = buscarCuenta(id);
        impedirCambioDeCuentaPropia(usuario, nombreAdministrador);

        usuario.rol = datos.rol();

        return convertirACuentaAdmin(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioDTO.CuentaAdmin cambiarEstado(
            Long id,
            UsuarioDTO.CambioEstado datos,
            String nombreAdministrador
    ) {
        if (datos == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debes indicar el estado de la cuenta"
            );
        }

        Usuario usuario = buscarCuenta(id);
        impedirCambioDeCuentaPropia(usuario, nombreAdministrador);

        usuario.activo = datos.activo();

        return convertirACuentaAdmin(usuarioRepository.save(usuario));
    }

    private Usuario buscarUsuarioActivo(String nombreUsuario) {
        return usuarioRepository
                .findByNombreUsuarioAndActivoTrue(nombreUsuario)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontró la cuenta"
                ));
    }

    private Usuario buscarCuenta(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontró la cuenta"
                ));
    }

    private void impedirCambioDeCuentaPropia(
            Usuario usuario,
            String nombreAdministrador
    ) {
        if (usuario.nombreUsuario.equalsIgnoreCase(nombreAdministrador)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No puedes cambiar tu propio rol o estado"
            );
        }
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim();
    }

    private void validarNombre(String nombreCompleto) {
        if (nombreCompleto.isBlank() || nombreCompleto.length() > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Ingresa un nombre de hasta 100 caracteres"
            );
        }
    }

    private void validarCorreo(String correo) {
        if (!correo.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
                || correo.length() > 160) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Ingresa un correo válido"
            );
        }
    }

    private void validarNombreUsuario(String nombreUsuario) {
        if (nombreUsuario.length() < 3 || nombreUsuario.length() > 60) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El nombre de usuario debe tener entre 3 y 60 caracteres"
            );
        }
    }

    private void validarPassword(String password) {
        if (password.length() < 8) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La contraseña debe tener al menos 8 caracteres"
            );
        }
    }

    private UsuarioDTO.Perfil convertirAPerfil(Usuario usuario) {
        return new UsuarioDTO.Perfil(
                usuario.id,
                usuario.nombreCompleto,
                usuario.correo,
                usuario.nombreUsuario,
                usuario.rol
        );
    }

    private UsuarioDTO.CuentaAdmin convertirACuentaAdmin(Usuario usuario) {
        return new UsuarioDTO.CuentaAdmin(
                usuario.id,
                usuario.nombreCompleto,
                usuario.correo,
                usuario.nombreUsuario,
                usuario.rol,
                usuario.activo
        );
    }
}