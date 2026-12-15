package cl.corpaliv.vinculacion.controller;

import cl.corpaliv.vinculacion.dto.SolicitudDTO;
import cl.corpaliv.vinculacion.dto.UsuarioDTO;
import cl.corpaliv.vinculacion.service.SolicitudService;
import cl.corpaliv.vinculacion.service.UsuarioService;

import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cuentas")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final SolicitudService solicitudService;

    public UsuarioController(
            UsuarioService usuarioService,
            SolicitudService solicitudService
    ) {
        this.usuarioService = usuarioService;
        this.solicitudService = solicitudService;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioDTO.Perfil registrar(
            @RequestBody UsuarioDTO.Registro datos
    ) {
        return usuarioService.registrar(datos);
    }

    @GetMapping("/perfil")
    public UsuarioDTO.Perfil obtenerPerfil(Principal principal) {
        return usuarioService.obtenerPerfil(principal.getName());
    }

    @PutMapping("/perfil")
    public UsuarioDTO.Perfil actualizarPerfil(
            Principal principal,
            @RequestBody UsuarioDTO.ActualizarPerfil datos
    ) {
        return usuarioService.actualizarPerfil(principal.getName(), datos);
    }

    @GetMapping("/mis-solicitudes")
    public List<SolicitudDTO.Propia> misSolicitudes(Principal principal) {
        return solicitudService.listarPropias(principal.getName());
    }
}