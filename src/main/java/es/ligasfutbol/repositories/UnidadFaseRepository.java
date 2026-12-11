package es.ligasfutbol.repositories;

import java.util.List;

import es.ligasfutbol.entities.UnidadFase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface UnidadFaseRepository extends JpaRepository<UnidadFase, Long> {

    List<UnidadFase> listarDeFase(long faseId);

    List<UnidadFase> listarGrupos(long faseId);
}
