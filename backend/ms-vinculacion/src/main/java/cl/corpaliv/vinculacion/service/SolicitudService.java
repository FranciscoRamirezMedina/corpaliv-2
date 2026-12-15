package cl.corpaliv.vinculacion.service;

import cl.corpaliv.vinculacion.dto.SolicitudDTO;
import cl.corpaliv.vinculacion.dto.SolicitudDTO.Cambiar;
import cl.corpaliv.vinculacion.dto.SolicitudDTO.Codigo;
import cl.corpaliv.vinculacion.dto.SolicitudDTO.Crear;
import cl.corpaliv.vinculacion.dto.SolicitudDTO.Estado;
import cl.corpaliv.vinculacion.model.RolUsuario;
import cl.corpaliv.vinculacion.model.Solicitud;
import cl.corpaliv.vinculacion.model.Usuario;
import cl.corpaliv.vinculacion.repository.SolicitudRepository;
import cl.corpaliv.vinculacion.repository.UsuarioRepository;

import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SolicitudService {

    private final SolicitudRepository repository;
    private final UsuarioRepository usuarioRepository;

    @Autowired
    public SolicitudService(
            SolicitudRepository repository,
            UsuarioRepository usuarioRepository
    ) {
        this.repository = repository;
        this.usuarioRepository = usuarioRepository;
    }

    // Mantiene compatibilidad con código que crea el servicio usando solo SolicitudRepository.
    public SolicitudService(SolicitudRepository repository) {
        this.repository = repository;
        this.usuarioRepository = null;
    }

    public Codigo crear(Crear data) {
        return crear(data, null);
    }

    public Codigo crear(Crear data, String nombreUsuarioAutenticado) {
        if (data == null
                || data.nombre() == null
                || data.nombre().trim().length() < 2
                || data.nombre().length() > 120
                || data.correo() == null
                || !data.correo().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
                || data.correo().length() > 254
                || data.mensaje() == null
                || data.mensaje().trim().length() < 10
                || data.mensaje().length() > 2000
                || data.modalidad() == null
                || !List.of(
                "Donación",
                "Voluntariado",
                "Alianza",
                "Capacitación"
        ).contains(data.modalidad())
                || !data.aceptaPrivacidad()
                || (data.telefono() != null
                && !data.telefono().isBlank()
                && !data.telefono().trim().matches("^[+0-9 ()-]{7,20}$"))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Datos inválidos"
            );
        }

        Solicitud solicitud = new Solicitud();
        solicitud.codigoSeguimiento = UUID.randomUUID().toString();
        solicitud.nombre = data.nombre().trim();
        solicitud.correo = data.correo().trim();
        solicitud.telefono = data.telefono();
        solicitud.modalidad = data.modalidad();
        solicitud.mensaje = data.mensaje().trim();
        solicitud.aceptaPrivacidad = true;

        asociarColaborador(solicitud, nombreUsuarioAutenticado);

        return new Codigo(repository.save(solicitud).codigoSeguimiento);
    }

    public Estado estado(String codigo) {
        if (codigo == null || !codigo.matches("[0-9a-fA-F-]{36}")) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        return repository.findByCodigoSeguimiento(codigo)
                .map(solicitud -> new Estado(solicitud.estado))
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public List<SolicitudDTO.Propia> listarPropias(String nombreUsuario) {
        return repository.buscarPorColaborador(nombreUsuario)
                .stream()
                .map(SolicitudDTO.Propia::desde)
                .toList();
    }

    public List<Solicitud> listar() {
        return repository.findAll();
    }

    public Solicitud detalle(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public Solicitud actualizar(Long id, Cambiar data) {
        if (data == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        Solicitud solicitud = detalle(id);

        if (data.nombre() != null) {
            if (data.nombre().trim().length() < 2
                    || data.nombre().length() > 120) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
            }

            solicitud.nombre = data.nombre().trim();
        }

        if (data.estado() != null) {
            if (!List.of(
                    "RECIBIDA",
                    "EN_REVISION",
                    "CONTACTADO",
                    "CONCRETADO",
                    "DESCARTADO"
            ).contains(data.estado())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
            }

            solicitud.estado = data.estado();
        }

        return repository.save(solicitud);
    }

    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        repository.deleteById(id);
    }

    private void asociarColaborador(
            Solicitud solicitud,
            String nombreUsuarioAutenticado
    ) {
        if (nombreUsuarioAutenticado == null
                || nombreUsuarioAutenticado.isBlank()
                || usuarioRepository == null) {
            return;
        }

        usuarioRepository
                .findByNombreUsuarioAndActivoTrue(nombreUsuarioAutenticado)
                .ifPresent(usuario -> {
                    if (usuario.rol != RolUsuario.COLABORADOR) {
                        throw new ResponseStatusException(
                                HttpStatus.FORBIDDEN,
                                "Solo un colaborador puede asociar la solicitud a su cuenta"
                        );
                    }

                    solicitud.usuario = usuario;
                });
    }
}