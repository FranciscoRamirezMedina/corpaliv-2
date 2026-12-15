package cl.corpaliv.vinculacion.repository;

import cl.corpaliv.vinculacion.model.Solicitud;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SolicitudRepository extends JpaRepository<Solicitud, Long> {

    Optional<Solicitud> findByCodigoSeguimiento(String codigo);

    @Query("""
            SELECT s
            FROM Solicitud s
            WHERE s.usuario.nombreUsuario = :nombreUsuario
            ORDER BY s.fechaCreacion DESC
            """)
    List<Solicitud> buscarPorColaborador(
            @Param("nombreUsuario") String nombreUsuario
    );
}