package es.ligasfutbol.repositories;

import java.time.Instant;
import java.util.Optional;

import es.ligasfutbol.entities.Partido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface PartidoRepository extends JpaRepository<Partido, Long> {

    Optional<Partido> bloquear(long partidoId);

    boolean tieneActa(long partidoId);

    boolean existeSolape(long partidoId, long campoId, Instant inicio, Instant fin);
}
