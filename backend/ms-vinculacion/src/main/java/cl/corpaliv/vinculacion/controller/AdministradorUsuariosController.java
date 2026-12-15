package cl.corpaliv.vinculacion.controller;

import cl.corpaliv.vinculacion.dto.UsuarioDTO;
import cl.corpaliv.vinculacion.service.UsuarioService;

import java.security.Principal;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/usuarios")
public class AdministradorUsuariosController {

    private final UsuarioService usuarioService;

    public AdministradorUsuariosController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public List<UsuarioDTO.CuentaAdmin> listar() {
        return usuarioService.listarCuentas();
    }

    @PutMapping("/{id}/rol")
    public UsuarioDTO.CuentaAdmin cambiarRol(
            @PathVariable Long id,
            @RequestBody UsuarioDTO.CambioRol datos,
            Principal principal
    ) {
        return usuarioService.cambiarRol(id, datos, principal.getName());
    }

    @PutMapping("/{id}/estado")
    public UsuarioDTO.CuentaAdmin cambiarEstado(
            @PathVariable Long id,
            @RequestBody UsuarioDTO.CambioEstado datos,
            Principal principal
    ) {
        return usuarioService.cambiarEstado(id, datos, principal.getName());
    }
}