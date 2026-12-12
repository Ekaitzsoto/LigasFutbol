package es.ligasfutbol.repositories;

import java.util.Optional;

import es.ligasfutbol.entities.PlantillaFase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface PlantillaFaseRepository extends JpaRepository<PlantillaFase, PlantillaFase.Clave> {
    Optional<PlantillaFase> buscarAnterior(long torneoId, long equipoId, int temporada, int fase);
}
