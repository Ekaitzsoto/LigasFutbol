package es.ligasfutbol.repositories;

import java.util.List;

import es.ligasfutbol.entities.Jornada;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface JornadaRepository extends JpaRepository<Jornada, Long> {

    List<Jornada> listarDeFase(long faseId);
}
