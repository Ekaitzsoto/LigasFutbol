package es.ligasfutbol.repositories;

import java.util.List;

import es.ligasfutbol.entities.Torneo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface TorneoRepository extends JpaRepository<Torneo, Long> {

    void bloquear(long torneoId);

    List<Torneo> findAllByOrderByNombreAscIdAsc();
}
