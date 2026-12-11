package es.ligasfutbol.repositories;

import es.ligasfutbol.entities.Equipo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface EquipoRepository extends JpaRepository<Equipo, Long> {
}
