package es.ligasfutbol.competicion;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TorneoRepository extends JpaRepository<Torneo, Long> {

    List<Torneo> findAllByOrderByNombreAscIdAsc();
}
