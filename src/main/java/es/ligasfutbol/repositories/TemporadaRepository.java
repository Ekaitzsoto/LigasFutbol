package es.ligasfutbol.repositories;

import java.util.Optional;

import es.ligasfutbol.entities.Temporada;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface TemporadaRepository extends JpaRepository<Temporada, Long> {

    Optional<Temporada> buscarPrimeraDeTorneo(long torneoId);
}
