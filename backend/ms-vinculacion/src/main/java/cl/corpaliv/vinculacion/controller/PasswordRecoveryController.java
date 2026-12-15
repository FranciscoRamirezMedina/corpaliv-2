package cl.corpaliv.vinculacion.controller;

import cl.corpaliv.vinculacion.dto.PasswordRecoveryDTO;
import cl.corpaliv.vinculacion.service.PasswordRecoveryService;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cuentas")
public class PasswordRecoveryController {

    private final PasswordRecoveryService recoveryService;

    public PasswordRecoveryController(
            PasswordRecoveryService recoveryService
    ) {
        this.recoveryService = recoveryService;
    }

    @PostMapping("/recuperar-clave")
    public PasswordRecoveryDTO.Mensaje solicitar(
            @RequestBody PasswordRecoveryDTO.Solicitar datos
    ) {
        return recoveryService.solicitar(datos);
    }

    @PostMapping("/restablecer-clave")
    public PasswordRecoveryDTO.Mensaje restablecer(
            @RequestBody PasswordRecoveryDTO.Restablecer datos
    ) {
        return recoveryService.restablecer(datos);
    }
}