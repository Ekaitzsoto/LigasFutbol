package es.ligasfutbol.repositories;

import java.util.List;

import es.ligasfutbol.entities.Acta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface ActaRepository extends JpaRepository<Acta, Long> {

    List<Acta> listarDeFase(long faseId);
}
