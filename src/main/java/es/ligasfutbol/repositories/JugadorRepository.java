package es.ligasfutbol.repositories;

import es.ligasfutbol.entities.Jugador;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface JugadorRepository extends JpaRepository<Jugador, Long> {
}
