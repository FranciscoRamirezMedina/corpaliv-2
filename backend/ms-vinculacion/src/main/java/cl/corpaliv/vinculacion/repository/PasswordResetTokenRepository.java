package cl.corpaliv.vinculacion.repository;

import cl.corpaliv.vinculacion.model.PasswordResetToken;
import cl.corpaliv.vinculacion.model.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PasswordResetTokenRepository
        extends JpaRepository<PasswordResetToken, Long> {

    Optional<PasswordResetToken> findByTokenHashAndUsadoFalse(String tokenHash);

    List<PasswordResetToken> findAllByUsuarioAndUsadoFalse(Usuario usuario);
}