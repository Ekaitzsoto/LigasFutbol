package es.ligasfutbol.repositories;

import java.time.Instant;
import java.util.List;

import es.ligasfutbol.entities.AsignacionArbitral;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface AsignacionArbitralRepository extends JpaRepository<AsignacionArbitral, Long> {

    List<AsignacionArbitral> listarDeFase(long faseId);

    boolean existeSolape(long partidoId, long arbitroId, Instant inicio, Instant fin);

    void eliminarDelTorneo(long torneoId, long arbitroId);
}
