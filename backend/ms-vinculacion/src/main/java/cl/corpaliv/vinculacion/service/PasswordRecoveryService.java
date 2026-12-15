package cl.corpaliv.vinculacion.service;

import cl.corpaliv.vinculacion.dto.PasswordRecoveryDTO;
import cl.corpaliv.vinculacion.model.PasswordResetToken;
import cl.corpaliv.vinculacion.model.Usuario;
import cl.corpaliv.vinculacion.repository.PasswordResetTokenRepository;
import cl.corpaliv.vinculacion.repository.UsuarioRepository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PasswordRecoveryService {

    private static final int DURACION_TOKEN_MINUTOS = 15;
    private static final int LARGO_MINIMO_PASSWORD = 8;

    private final UsuarioRepository usuarioRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final CorreoService correoService;
    private final SecureRandom secureRandom = new SecureRandom();

    public PasswordRecoveryService(
            UsuarioRepository usuarioRepository,
            PasswordResetTokenRepository tokenRepository,
            PasswordEncoder passwordEncoder,
            CorreoService correoService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.correoService = correoService;
    }

    @Transactional
    public PasswordRecoveryDTO.Mensaje solicitar(
            PasswordRecoveryDTO.Solicitar datos
    ) {
        if (datos == null
                || datos.correo() == null
                || !datos.correo().trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Ingresa un correo válido"
            );
        }

        String correo = datos.correo()
                .trim()
                .toLowerCase(Locale.ROOT);

        var usuarioEncontrado = usuarioRepository.findByCorreoAndActivoTrue(correo);

        if (usuarioEncontrado.isEmpty()) {
            return new PasswordRecoveryDTO.Mensaje(
                    "Si existe una cuenta activa con ese correo, recibirá instrucciones."
            );
        }

        Usuario usuario = usuarioEncontrado.get();

        tokenRepository.findAllByUsuarioAndUsadoFalse(usuario)
                .forEach(tokenAnterior -> tokenAnterior.usado = true);

        tokenRepository.saveAll(
                tokenRepository.findAllByUsuarioAndUsadoFalse(usuario)
        );

        String tokenPlano = generarToken();
        String tokenHash = calcularHash(tokenPlano);

        PasswordResetToken token = new PasswordResetToken(
                usuario,
                tokenHash,
                Instant.now().plus(DURACION_TOKEN_MINUTOS, ChronoUnit.MINUTES)
        );

        tokenRepository.save(token);

        try {
            correoService.enviarCodigoRecuperacion(correo, tokenPlano);
        } catch (MailException error) {
            token.usado = true;
            tokenRepository.save(token);

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "No se pudo enviar el correo de recuperación"
            );
        }

        return new PasswordRecoveryDTO.Mensaje(
                "Si existe una cuenta activa con ese correo, recibirá instrucciones."
        );
    }

    @Transactional
    public PasswordRecoveryDTO.Mensaje restablecer(
            PasswordRecoveryDTO.Restablecer datos
    ) {
        if (datos == null
                || datos.correo() == null
                || datos.token() == null
                || datos.nuevaPassword() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Completa el correo, el código y la nueva contraseña"
            );
        }

        String correo = datos.correo()
                .trim()
                .toLowerCase(Locale.ROOT);
        String tokenPlano = datos.token().trim();

        if (datos.nuevaPassword().length() < LARGO_MINIMO_PASSWORD) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La contraseña debe tener al menos 8 caracteres"
            );
        }

        Usuario usuario = usuarioRepository
                .findByCorreoAndActivoTrue(correo)
                .orElseThrow(this::tokenInvalido);

        String tokenHash = calcularHash(tokenPlano);

        PasswordResetToken token = tokenRepository
                .findByTokenHashAndUsadoFalse(tokenHash)
                .orElseThrow(this::tokenInvalido);

        if (!token.usuario.id.equals(usuario.id)
                || !token.expiraEn.isAfter(Instant.now())) {
            throw tokenInvalido();
        }

        usuario.passwordHash = passwordEncoder.encode(datos.nuevaPassword());
        usuarioRepository.save(usuario);

        token.usado = true;
        tokenRepository.save(token);

        tokenRepository.findAllByUsuarioAndUsadoFalse(usuario)
                .forEach(tokenPendiente -> tokenPendiente.usado = true);

        tokenRepository.saveAll(
                tokenRepository.findAllByUsuarioAndUsadoFalse(usuario)
        );

        return new PasswordRecoveryDTO.Mensaje(
                "La contraseña se actualizó correctamente."
        );
    }

    private String generarToken() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    private String calcularHash(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);
        } catch (Exception error) {
            throw new IllegalStateException(
                    "No se pudo procesar el código de recuperación",
                    error
            );
        }
    }

    private ResponseStatusException tokenInvalido() {
        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El código no es válido o ya venció"
        );
    }
}