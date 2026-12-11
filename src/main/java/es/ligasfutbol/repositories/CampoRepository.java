package es.ligasfutbol.repositories;

import java.util.List;

import es.ligasfutbol.entities.Campo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface CampoRepository extends JpaRepository<Campo, Long> {

    boolean bloquear(long campoId);

    boolean estaHabilitado(long temporadaId, long campoId);

    List<Campo> listarDeTemporada(long temporadaId);
}
