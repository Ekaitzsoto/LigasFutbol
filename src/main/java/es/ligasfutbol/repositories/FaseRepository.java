package es.ligasfutbol.repositories;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import es.ligasfutbol.entities.Fase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface FaseRepository extends JpaRepository<Fase, Long> {

    Optional<Fase> buscarParaDetalle(long torneoId);

    Optional<Fase> buscarPrimeraDeTemporada(long temporadaId);

    Optional<Fase> buscarParaOrganizacion(long torneoId);

    Optional<Fase> bloquearParaOrganizacion(long torneoId);

    Optional<Fase> buscarUltimaDeTorneo(long torneoId, boolean bloquear);

    List<Fase> bloquearProgramadas(Instant ahora);
}
