package es.ligasfutbol.repositories;

import es.ligasfutbol.entities.RepresentanteEquipo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface RepresentanteEquipoRepository extends JpaRepository<RepresentanteEquipo, Long> {
}
